"""Build the offline consumer-research report. No Android behavior is changed.

Run with the bundled Python runtime. --fetch-images downloads only the eight
public, attributed reference images listed in research-data.json. Subsequent
builds use the local copies. No user app/network/message data is read.
"""

from pathlib import Path
import argparse
import base64
import hashlib
import html
import json
import mimetypes
import re
import urllib.request

ROOT = Path(__file__).resolve().parents[1]
RESEARCH = ROOT / "docs/research/2026-10-19-consumer-security"
OUT = ROOT / "output/research"
DATA = json.loads((RESEARCH / "research-data.json").read_text(encoding="utf-8"))
SOURCES = {s["id"]: s for s in DATA["sources"]}
esc = html.escape


def ref(ids):
    return " · ".join(
        f'<a href="{esc(SOURCES[i]["url"], quote=True)}" target="_blank" rel="noopener noreferrer">{i}</a>'
        for i in ids
    )


def uri(path):
    mime = mimetypes.guess_type(path.name)[0] or "application/octet-stream"
    if path.suffix == ".ttf":
        mime = "font/ttf"
    return f"data:{mime};base64," + base64.b64encode(path.read_bytes()).decode()


def update_dossiers():
    path = RESEARCH / "research.md"
    text = path.read_text(encoding="utf-8").split("<!-- GENERATED-DOSSIERS -->")[0]
    for source in DATA["sources"]:
        linked = f'[{source["id"]}]({source["url"]})'
        repeated = linked + f'({source["url"]})'
        while repeated in text:
            text = text.replace(repeated, linked)
    text = re.sub(
        r"\[(S\d+(?:,S\d+)*)\](?!\()",
        lambda m: ", ".join(f'[{i}]({SOURCES[i]["url"]})' for i in m[1].split(",")),
        text,
    )
    text += "<!-- GENERATED-DOSSIERS -->\n\n"
    for i, c in enumerate(DATA["competitors"], 1):
        text += f'### {i:02d}. {c["name"]}\n\n'
        text += f'**Platform:** {c["platform"]} · **Family:** {c["category"]} · **Evidence:** {c["evidence"]}\n\n'
        for key, label in [("features", "Features"), ("flow", "UI and journey"),
                           ("implementation", "Implementation evidence"),
                           ("borrow", "Lesson for SecureX"), ("limits", "Limits")]:
            text += f'**{label}.** {c[key]}\n\n'
        text += "Sources: " + ", ".join(
            f'[{s}: {SOURCES[s]["title"]}]({SOURCES[s]["url"]})' for s in c["sources"]
        ) + ".\n\n"
    text += "## 13. Primary-source register\n\nAccess date for all entries: 19 October 2026. Product/help pages and indexed snippets are not independent verification.\n\n"
    for s in DATA["sources"]:
        text += f'- **{s["id"]}** [{s["title"]}]({s["url"]}) — {s["type"]}.\n'
    path.write_text(text, encoding="utf-8")


def make_report(fetch_images=False):
    OUT.mkdir(parents=True, exist_ok=True)
    assets = OUT / "reference-images"
    assets.mkdir(exist_ok=True)
    image_records = []
    for item in DATA["images"]:
        suffix = ".jpg" if ".jpeg" in item["url"] else ".png"
        path = assets / (item["id"] + suffix)
        if fetch_images and not path.exists():
            request = urllib.request.Request(item["url"], headers={"User-Agent": "Mozilla/5.0"})
            with urllib.request.urlopen(request, timeout=30) as response:
                content = response.read(12_000_001)
                if len(content) > 12_000_000:
                    raise ValueError("Reference image exceeds size limit")
                path.write_bytes(content)
        if not path.exists():
            raise FileNotFoundError(f"Missing {path}; run once with --fetch-images")
        image_records.append({"id": item["id"], "url": item["url"],
                              "bytes": path.stat().st_size,
                              "sha256": hashlib.sha256(path.read_bytes()).hexdigest()})
        item["embedded"] = uri(path)

    profile_html = []
    for n, c in enumerate(DATA["competitors"], 1):
        fields = "".join(
            f'<div><h4>{title}</h4><p>{esc(c[key])}</p></div>'
            for key, title in [("features", "What it offers"), ("flow", "UI & journey evidence"),
                               ("implementation", "How it works: known limits"),
                               ("borrow", "Borrow for SecureX"), ("limits", "Do not assume")]
        )
        profile_html.append(f'''<details class="competitor" data-category="{esc(c['category'])}"
            data-platform="{esc(c['platform'])}" data-search="{esc(json.dumps(c, ensure_ascii=False).lower(), quote=True)}">
            <summary><span class="index">{n:02}</span><span class="profile-name">{esc(c['name'])}<small>{esc(c['platform'])}</small></span>
            <span class="evidence">{esc(c['evidence'])}</span><span class="plus" aria-hidden="true">+</span></summary>
            <div class="profile-content">{fields}<p class="source-line">Primary evidence: {ref(c['sources'])}</p></div></details>''')

    gallery = "".join(f'''<figure><button class="image-button" type="button" data-image="{i}"
        aria-label="Enlarge {esc(item['title'])}"><img loading="lazy" src="{item['embedded']}"
        alt="Published reference: {esc(item['title'])}"></button><figcaption><strong>{esc(item['title'])}</strong>
        <p>{esc(item['lesson'])}</p><span class="source-line">Published screenshot · {ref([item['source']])}</span></figcaption></figure>'''
        for i, item in enumerate(DATA["images"]))
    sources = "".join(f'''<li><span>{s['id']}</span><div><a href="{esc(s['url'], quote=True)}" target="_blank" rel="noopener noreferrer">{esc(s['title'])}</a>
        <small>{esc(s['type'])} · accessed 19 Oct 2026</small></div></li>''' for s in DATA["sources"])
    findings = [
        ("01", "Home", "A report before a task", "Health summary, scope copy and refresh precede quick tools.", "Move link, QR and message tasks first; make health compact.", "HomeScreen.kt"),
        ("02", "Permissions", "73 decisions without a starting point", "The review filter includes any observed grant or declared special capability; it is not a danger classifier.", "Start with sensitive-access categories; keep All apps secondary.", "PermissionInspectorViewModel.kt"),
        ("03", "App identity", "Every app gets the same symbol", "InspectorAppRow uses a generic Apps icon.", "Load real OS icons transiently for already visible apps; handle missing icons.", "InspectorAppRow.kt"),
        ("04", "Settings handoff", "Explanation, then more searching", "Permission detail ends at app information settings.", "One visual route, one supported Manage action, explicit recheck on return.", "InspectorPermissionDetail.kt / InspectorSettingsNavigator.kt"),
        ("05", "Control", "A switch would promise too much", "No consumer revocation capability exists in SecureX.", "Use Manage. Exact permission routes need public support and device evidence.", "InspectorSettingsNavigator.kt"),
        ("06", "Network", "The same report in several layers", "Summary, facts, retained findings and check list can repeat information.", "One connection diagram; current facts once; older findings separate.", "WifiAnalyzerScreen.kt"),
        ("07", "Unknowns", "A result with no useful next step", "Passive APIs intentionally return partial observations.", "Show the specific known reason and a sensible next step; never fabricate a pass.", "AndroidNetworkPostureProvider.kt"),
        ("08", "Detection", "UI cannot supply a missing engine", "Both detector bindings are intentionally unavailable; local rules remain.", "Show local-check coverage; keep model integration as a separate evaluated handoff.", "DetectorModule.kt"),
        ("09", "Messages", "One report becomes many", "Per-link result components repeat across extracted links.", "One message summary, compact canonical-host rows and selected detail.", "SmsScannerScreen.kt"),
        ("10", "Device", "Different labels, same destination", "Privacy and app indicators open the same inspector entry.", "Distinct permission/special-access entry states in the same feature.", "DeviceScreen.kt"),
        ("11", "Actions", "A report where an action should be", "Summary and multiline notes precede findings.", "Show a source-backed next action; preserve severity/time and unknown history.", "ActionCenterScreen.kt"),
        ("12", "First run", "Explaining before experiencing", "Welcome/setup mostly render text and feature descriptions.", "A skippable visual demonstration; Camera only when choosing QR.", "WelcomeScreen.kt / SetupScreen.kt"),
        ("13", "Learning", "An article stack", "Awareness uses a sequence of text notes.", "Short synthetic scenarios with a choice, reveal and safe next step.", "AwarenessScreen.kt"),
        ("14", "Screen space", "Chrome competes with the job", "v3 reserves masthead, a Settings utility row and five-destination navigation.", "Test compact/adaptive alternatives; update ADR-0011 before shell changes.", "DESIGN-RULES.md / ADR-0011"),
        ("15", "Smoothness", "The cause is still unmeasured", "Owner experience and older ledger frame overruns warrant investigation.", "Trace current release-build journeys on matched physical devices.", "phase-9-gates.md"),
    ]
    finding_html = "".join(f'''<article class="finding"><span class="eyebrow">F{n} / {esc(area)}</span><h3>{esc(title)}</h3>
        <p>{esc(problem)}</p><div class="fix"><strong>Change</strong><p>{esc(fix)}</p></div><small class="code-ref">{esc(path)}</small></article>'''
        for n, area, title, problem, fix, path in findings)
    flow_rows = [
        ("Device & health", "Observed setting → short state → supported action", "Keep coverage/time and unknowns; no new patch cutoffs or overall score."),
        ("Link result", "Destination host → verdict → safe next step → evidence", "Canonical host stays LTR. Preserve URL content; don't open suspicious links."),
        ("QR", "Contextual Camera → frame → destination → analyze", "Deny/paste path, opaque instruction panel, real lifecycle and buffer tests."),
        ("Message", "Paste/share → message verdict → compact link rows", "Every host remains visible; failed/omitted links stay explicit. No inbox permission."),
        ("Actions", "One next action → remaining findings → missing assessments", "Same source truth and ordering. Settings launch is never resolution."),
        ("Timeline & history", "Date groups → coded changes / redacted hosts → detail", "Observation time is not exact change time. URL history remains opt-in."),
        ("Settings & data", "Short rows → current selection → explicit save/delete", "Busy, retry, labeled consent; health deletion preserves URL consent."),
        ("Awareness", "Illustrated synthetic scenario → choose → reveal", "Offline learning only; no simulated model result or engagement telemetry."),
    ]
    flow_html = "".join(f'<tr><th scope="row">{esc(a)}</th><td>{esc(b)}</td><td>{esc(c)}</td></tr>' for a,b,c in flow_rows)
    bets = [
        ("Repair first", "Permission groups + real icons", "Use current grant data. Bound memory-only icon loading; add no inventory or privileges."),
        ("Repair first", "Visual guides + short onboarding", "Demonstrate a job. Ask Camera only in QR context; denial remains useful."),
        ("Repair first", "Reason-aware network results", "Known facts first, unavailable fields clearly grouped, previous findings separate."),
        ("Separate capability", "Evaluated content detectors", "Preserve detector interfaces and policy. No training, downloading or simulation in this task."),
        ("ADR + privacy review", "Live reputation / scam filtering", "Needs network or sensitive background access, store-policy review and real evaluation."),
        ("ADR + privacy review", "Firewall / tracker blocking", "VpnService, routing/lifecycle tests and VPN coexistence; changes today's offline boundary."),
        ("Low current fit", "Breach / identity services", "Needs service infrastructure and identity data. Not necessary for a useful offline core."),
        ("Keep deferred", "Scores, cleaners, vaults, anti-theft", "Scores need calibrated policy; other tools add separate security and support responsibilities."),
    ]
    bet_html = "".join(f'<article class="bet"><span class="eyebrow">{esc(a)}</span><h3>{esc(b)}</h3><p>{esc(c)}</p></article>' for a,b,c in bets)
    packets = [
        ("A", "Evidence & prototype", "Confirm installed artifact, task hierarchy and novice tasks. Amend design/ADR contracts for shell changes before app code."),
        ("B", "Home & permissions", "Task-first entry; grouped grants; transient app icons; real Settings handoff. Test partial/empty/error/cancellation and missing apps."),
        ("C", "Network & device", "Single-source facts, explicit unavailable reasons and current/previous separation. Preserve all policies and storage behavior."),
        ("D", "Content & first run", "Compact URL/QR/SMS results, Camera context and optional synthetic learning. Test hosts, omissions, denial, repeated shares and recreation."),
        ("E", "Actions & controls", "Finding-first work; grouped history; visual data map. Preserve atomic writes/deletion, consent and verification semantics."),
        ("F", "Measured validation", "AR/EN, themes, large text, narrow/landscape, TalkBack and current physical-device performance; matched novice study and honest evidence ledger."),
    ]
    packet_html = "".join(f'<article class="packet"><span>{a}</span><div><h3>{esc(b)}</h3><p>{esc(c)}</p></div></article>' for a,b,c in packets)
    logos = ROOT / "new designs/redesign-v3-2026-10-12/assets"
    fonts = uri(logos / "regular.ttf")
    client_data = {"images":[{k:v for k,v in x.items() if k in ["embedded","title","lesson","source"]} for x in DATA["images"]],
                   "logoLight":uri(logos/"wordmark-light.svg"),"logoDark":uri(logos/"wordmark-dark.svg")}
    template = (Path(__file__).with_name("consumer_security_report_template.html")).read_text(encoding="utf-8")
    replacements = {"FONT_DATA":fonts,"FINDINGS":finding_html,"FLOWS":flow_html,"GALLERY":gallery,
                    "PROFILES":"".join(profile_html),"BETS":bet_html,"PACKETS":packet_html,
                    "SOURCES":sources,"CLIENT_DATA":json.dumps(client_data,ensure_ascii=False).replace("</","<\\/")}
    for key,value in replacements.items():
        template = template.replace("{{"+key+"}}",value)
    if re.search(r"\{\{[A-Z_]+\}\}",template):
        raise ValueError("Unexpanded template variable")
    target=OUT/"securex-consumer-reset-2026-10-19.html"
    target.write_text(template,encoding="utf-8")
    (OUT/"reference-image-provenance.json").write_text(json.dumps(image_records,indent=2),encoding="utf-8")
    print(json.dumps({"file":str(target),"bytes":target.stat().st_size,"profiles":len(DATA['competitors']),
                      "sources":len(DATA['sources']),"inspected_images":len(DATA['images'])},indent=2))


if __name__ == "__main__":
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--fetch-images",action="store_true")
    args=parser.parse_args()
    update_dossiers()
    make_report(args.fetch_images)
