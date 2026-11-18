"""Exercise the production locking policy with local synthetic Maven artifacts.

Run with JAVA_HOME and GRADLE_USER_HOME configured as for the Android build.
No network, app content, lock regeneration or production dependencies are involved.
"""

import json
import os
from pathlib import Path
import subprocess
import tempfile
import zipfile


def main():
    root = Path(__file__).resolve().parents[1]
    evidence = root / 'output/tmp/dependency-locking-regression'
    evidence.mkdir(parents=True, exist_ok=True)
    fixture = Path(tempfile.mkdtemp(prefix='fixture-', dir=evidence))
    for version in ('1.0', '2.0'):
        directory = fixture / 'repo/example/fixture' / version
        directory.mkdir(parents=True)
        (directory / f'fixture-{version}.pom').write_text(
            '<project><modelVersion>4.0.0</modelVersion><groupId>example</groupId>'
            f'<artifactId>fixture</artifactId><version>{version}</version></project>')
        with zipfile.ZipFile(directory / f'fixture-{version}.jar', 'w') as archive:
            archive.writestr('fixture.txt', 'Synthetic dependency-locking regression fixture')
    (fixture / 'settings.gradle').write_text("rootProject.name = 'locking-regression'\n")
    (fixture / 'gradle.lockfile').write_text(
        'example:fixture:1.0=runtimeClasspath,brokenRuntimeClasspath\nempty=\n')
    policy = (root / 'gradle/dependency-locking.gradle.kts').as_posix()
    (fixture / 'build.gradle').write_text("apply from: '" + policy + "'\n" + r'''
repositories { maven { url = uri('repo') } }
configurations {
    runtimeClasspath { canBeConsumed = false }
    brokenRuntimeClasspath { canBeConsumed = false }
    missingRuntimeClasspath { canBeConsumed = false }
    outgoing {
        canBeResolved = false
        canBeConsumed = true
        attributes.attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage, Usage.JAVA_RUNTIME))
    }
}
dependencies {
    runtimeClasspath 'example:fixture:1.0'
    brokenRuntimeClasspath 'example:fixture:2.0'
    missingRuntimeClasspath 'example:fixture:1.0'
}
tasks.register('verifyPolicy') {
    doLast {
        def ide = project.hasProperty('android.injected.build.model.v2') ||
            project.hasProperty('android.injected.build.model.only')
        assert dependencyLocking.lockMode.get().name() == (ide ? 'DEFAULT' : 'STRICT')
        def expectLockFailure = { configuration ->
            def failure = null
            try { configuration.resolve() } catch (Exception error) { failure = error }
            assert failure != null : "Expected locking failure for ${configuration.name}"
            def messages = []
            for (def error = failure; error != null; error = error.cause) {
                messages.add(error.message ?: '')
            }
            assert messages.join(' ').toLowerCase().contains('lock') : messages
        }
        def checkCopy = {
            def copy = configurations.runtimeClasspath.copyRecursive()
            copy.canBeConsumed = false
            copy.resolutionStrategy.dependencySubstitution.all {
                if (it.requested instanceof org.gradle.api.artifacts.component.ModuleComponentSelector) {
                    it.useTarget(project)
                }
            }
            if (ide) { assert copy.resolve().empty } else { expectLockFailure(copy) }
        }
        checkCopy()
        assert configurations.runtimeClasspath.singleFile.name == 'fixture-1.0.jar'
        // Repeated copies and copying after original resolution must also work in IDE mode.
        checkCopy()
        expectLockFailure(configurations.brokenRuntimeClasspath)
        expectLockFailure(configurations.missingRuntimeClasspath)
        println 'PASS: copy handling, valid locks, version mismatch and missing real lock state'
    }
}
''')
    java = Path(os.environ['JAVA_HOME']) / 'bin' / ('java.exe' if os.name == 'nt' else 'java')
    base = [str(java), '-classpath', str(root / 'gradle/wrapper/gradle-wrapper.jar'),
            'org.gradle.wrapper.GradleWrapperMain', '-p', str(fixture), 'verifyPolicy',
            '--offline', '--no-daemon', '--no-configuration-cache', '--max-workers=1',
            '-Dorg.gradle.jvmargs=-Xmx512m -XX:ActiveProcessorCount=2 -XX:+UseSerialGC']
    results = []
    for name, flags in [('cli-strict', []),
                        ('ide-v2', ['-Pandroid.injected.build.model.v2=true']),
                        ('ide-v1', ['-Pandroid.injected.build.model.only=true'])]:
        run = subprocess.run(base + flags, cwd=root, capture_output=True, text=True, timeout=180)
        (evidence / f'{name}.log').write_text(run.stdout + run.stderr, encoding='utf-8')
        passed = run.returncode == 0 and 'PASS: copy handling' in run.stdout
        results.append({'mode': name, 'passed': passed, 'exit_code': run.returncode})
        print(f'{name}: {"passed" if passed else "FAILED"}', flush=True)
    (evidence / 'results.json').write_text(json.dumps(results, indent=2) + '\n')
    return int(not all(result['passed'] for result in results))


if __name__ == '__main__':
    raise SystemExit(main())
