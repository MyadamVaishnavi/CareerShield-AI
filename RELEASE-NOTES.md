# CareerShield AI 0.1.0 Stage 7 local release candidate

The executable uses Maven coordinates `com.careershield:careershield-ai:0.1.0-SNAPSHOT`. It ships with guided employer verification and the rules-only workflow. Hosted AI and automated employer verification remain disabled.

- Executable JAR: `target/careershield-ai-0.1.0-SNAPSHOT.jar`
- Local bundle: `target/releases/careershield-ai-0.1.0-stage7.zip`
- Size: 24,639,512 bytes
- SHA-256: `da63edd47ed58a9edae9f4adcbdb792e92edfc68169772370b233b12019d340`
- Start: `java -jar careershield-ai-0.1.0-SNAPSHOT.jar --spring.profiles.active=prod`
- Health: HTTP 200 and `ok` at `http://127.0.0.1:8080/healthz`
- Local checks: Java 17.0.21.1, Maven 122 passed, separate-directory production JAR passed, Edge smoke passed at 360/768/1280/1920 px.
- Docker and public ingress still require execution. Local shutdown was exercised by process cleanup. Linux container SIGTERM drain and hosted health remain to be verified.
- Try the fictional package, interview fee, legitimate interview and ambiguous recruitment examples. The tool cannot clear recruiter authorization. Missing listings and a lack of detected indicators still require independent checks.
- See the [deployment guide](DEPLOYMENT-GUIDE.md), [project overview](README.md) and [Stage 7 evaluation output](evaluation/results/stage7-v4-detection.json).
