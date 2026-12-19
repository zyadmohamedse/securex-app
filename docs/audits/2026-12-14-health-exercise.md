# Health policy exercise · 14 December 2026

[Return to the product assessment](2026-12-14-product-assessment.md)

**Purpose.** Check whether ordinary access becomes a persistent task, whether saved outcomes can prove improvement, and whether Home and the scan result agree. This records behavior at 72ba007f. It does not prescribe new severity or weights.

## Execution

A temporary Kotlin JVM runner used the local Kotlin 2.4.20 compiler, coroutines 1.11.0, javax.inject and the existing core model JAR. The run compiled the current health policy, normalization, refresh, timeline, action projection, Home assessment, overview and basic network projection source. The pure HealthUiState declaration and reviewCount functions were extracted from the UI files to avoid Android resources. The pick function wraps the actual finding-selection expression at DeviceAssessmentGallery.kt lines 375–382. No Compose rendering or platform APIs ran. The compiler reported unnecessary safe calls in ProjectHealthActions and a JVM deprecation notice. The final run completed successfully.

All observations and identifiers below are synthetic. A single provider returns all 14 policy entries in device, network and application order. The data store is an in-memory test double. Its event list records only the most recent transition. The clock advances once per scan. No ML inference, traffic, external services or user records are involved.

## Raw output

```text
baseline home=NO_FINDINGS/null deviceRow=PARTIAL networkRow=OK result=null  assessed=6/14 passed=6 current=0 open=[] events=[]
personalFresh home=NO_FINDINGS/null deviceRow=PARTIAL networkRow=OK result=null  assessed=5/14 passed=5 current=0 open=[] events=[]
oneCamera home=REVIEW/APP_PERMISSION_GRANTS deviceRow=REVIEW networkRow=OK result=APP_PERMISSION_GRANTS  assessed=7/14 passed=6 current=1 open=[APP_PERMISSION_GRANTS:true] events=[FINDING_OPENED]
removed home=REVIEW/APP_PERMISSION_GRANTS deviceRow=REVIEW networkRow=OK result=APP_PERMISSION_GRANTS  assessed=6/14 passed=6 current=0 open=[APP_PERMISSION_GRANTS:false] events=[]
declaration home=REVIEW/APP_SPECIAL_CAPABILITIES deviceRow=REVIEW networkRow=OK result=APP_SPECIAL_CAPABILITIES  assessed=7/14 passed=6 current=1 open=[APP_SPECIAL_CAPABILITIES:true, APP_PERMISSION_GRANTS:false] events=[FINDING_OPENED]
lockOff home=REVIEW/SECURE_LOCK deviceRow=REVIEW networkRow=OK result=SECURE_LOCK  assessed=6/14 passed=5 current=1 open=[SECURE_LOCK:true] events=[]
lockOn home=NO_FINDINGS/null deviceRow=PARTIAL networkRow=OK result=null  assessed=6/14 passed=6 current=0 open=[] events=[FINDING_CLEARED]
open home=REVIEW/WIFI_SECURITY deviceRow=PARTIAL networkRow=REVIEW result=WIFI_SECURITY  assessed=6/14 passed=5 current=1 open=[WIFI_SECURITY:true] events=[FINDING_OPENED]
personal home=REVIEW/WIFI_SECURITY deviceRow=PARTIAL networkRow=REVIEW result=WIFI_SECURITY  assessed=5/14 passed=5 current=0 open=[WIFI_SECURITY:false] events=[]
wpa3 home=NO_FINDINGS/null deviceRow=PARTIAL networkRow=OK result=null  assessed=6/14 passed=6 current=0 open=[] events=[FINDING_CLEARED]
mixed home=REVIEW/APP_PERMISSION_GRANTS deviceRow=REVIEW networkRow=REVIEW result=USB_DEBUGGING  assessed=7/14 passed=4 current=3 open=[APP_PERMISSION_GRANTS:true, USB_DEBUGGING:true, WIFI_SECURITY:true] events=[FINDING_OPENED, FINDING_OPENED, FINDING_OPENED]
```

**Reading the trace.** “current” counts warning or failure outcomes in the latest readings. “open” includes retained issues and its Boolean records whether the issue was reconfirmed. “deviceRow” is Home’s Device category. “networkRow” is the Home basic network checkup. “result” is the selected issue on the combined result screen. A retained item marked false does not assert that the condition still exists.

- The baseline and personalFresh runs have no previous warning. The latter shows OK for the network projection even though one fewer check has an assessed outcome.
- One tracked grant produces an open item. Removing the grant produces no clearance event. A declared overlay capability with no enabled-access observation produces another warning.
- After resetting the synthetic store, screen lock off then on produces an actual clearance. Open Wi-Fi followed by personal Wi-Fi retains the old issue. An observed WPA3 result clears it without establishing that this was the same network.
- The final three low-severity items share a time. Home and the result disagree on the first item. The example checks a deterministic tie, not which condition is more prevalent.

## Fixture source

For a repeat, use the sources at this revision in a temporary JVM source set with the imports below, the extracted UI functions described above and a wrapper named pick returning the first finding from the combined result expression. No build configuration change is necessary. The main fixture is reproduced here for inspection.

```kotlin
import com.securex.core.domain.health.*
import com.securex.core.model.*
import com.securex.core.model.health.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.runBlocking
import com.securex.core.ui.health.*
import com.securex.feature.home.*
fun main()=runBlocking {
 var apps=listOf<InspectedApp>()
 var lock=true
 var usb=false
 var wifi=WifiSecurityType.WPA3
 var tick=0L
 val app=InspectedApp("test.example",setOf(PermissionCluster.CAMERA),emptySet(),InstallSourceStatus.UNKNOWN)
 val repo=object:HealthRepository {
  override val snapshot=MutableStateFlow<HealthSnapshot?>(null)
  override val timeline=MutableStateFlow(emptyList<HealthTimelineEvent>())
  override suspend fun replace(snapshot:HealthSnapshot){timeline.value=healthTimelineChanges(this.snapshot.value,snapshot);this.snapshot.value=snapshot}
  override suspend fun clear(){snapshot.value=null;timeline.value=emptyList()}
 }
 val provider=object:HealthCheckProvider{
  override val checkIds=HealthCheckId.entries.toSet()
  override suspend fun assess()=DeviceProtectionPolicy().evaluate(DeviceProtectionFacts(lock,34,5,false,usb))+
   NetworkPosturePolicy().evaluate(NetworkPostureFacts(true,CapabilityAvailability.AVAILABLE,wifi,false,true,false,CapabilityAvailability.AVAILABLE,true,false))+
   AppInspectionPolicy().evaluate(AppInspection(apps,false))
 }
 val run=RunSecurityHealthRefresh(setOf(provider),repo,object:HealthClock { override fun nowMillis()=++tick })
 suspend fun step(tag:String){
  val snap=run()
  val s=CalculateSecurityHealth()(snap)!!
  val a=ProjectHealthActions()(snap)
  val ui=HealthUiState(snap,s,false)
  val home=ui.homeAssessment()
  val device=ui.overview(SecurityDomain.DEVICE_PROTECTION,SecurityDomain.PRIVACY,SecurityDomain.APPLICATION_TRUST)
  val gallery=pick(snap)
  println("$tag home=${home.status}/${home.finding?.issue?.id} deviceRow=${device.status} networkRow=${ui.networkCheckup()} result=${gallery?.id}  assessed=${s.assessed}/${s.total} passed=${s.passed} current=${s.review} open=${a.findings.map{it.issue.id+":"+it.reconfirmed}} events=${repo.timeline.value.map{it.change}}")
 }
 step("baseline");wifi=WifiSecurityType.PERSONAL;step("personalFresh");wifi=WifiSecurityType.WPA3
 apps=listOf(app); step("oneCamera")
 apps=listOf(app.copy(grantedClusters=emptySet()));step("removed")
 apps=listOf(app.copy(grantedClusters=emptySet(),declaredSpecialAccess=setOf(SpecialAccess.OVERLAY)));step("declaration")
 repo.clear();apps=emptyList();lock=false;step("lockOff")
 lock=true;step("lockOn")
 wifi=WifiSecurityType.OPEN;step("open")
 wifi=WifiSecurityType.PERSONAL;step("personal")
 wifi=WifiSecurityType.WPA3;step("wpa3")
 apps=listOf(app);usb=true;wifi=WifiSecurityType.OPEN;step("mixed")
}
```

The results demonstrate the supplied cases. They do not establish Android visibility for any real app, device coverage, aggregate detection quality or participant behavior.
