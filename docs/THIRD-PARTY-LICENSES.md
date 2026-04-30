# Third-Party Licenses

This document lists the direct third-party dependencies of
**Plataforma de Timbrado Next Technologies** (`plataforma-timbrado-next-technologies:1.0.0`).

This project is distributed under the **GNU Affero General Public License v3.0** (AGPL-3.0).
See [LICENSE](../LICENSE) for the full text.

---

## Dependencies

### com.itextpdf:itextpdf:5.5.13.3
- **License**: GNU Affero General Public License v3.0 with Additional Terms (Section 7)
- **Additional Terms**: The "producer line" in every PDF created or manipulated using iText must
  be preserved. This project complies by not removing the producer metadata that iText adds
  automatically.
- **Homepage**: https://itextpdf.com
- **Source**: https://github.com/itext/itextpdf
- **Terms of Use**: https://itextpdf.com/terms-of-use/

---

### org.springframework.boot:spring-boot-starter-web:2.5.12
- **License**: Apache License 2.0
- **Homepage**: https://spring.io/projects/spring-boot
- **Source**: https://github.com/spring-projects/spring-boot

### org.springframework.boot:spring-boot-starter-parent:2.7.18
- **License**: Apache License 2.0
- **Homepage**: https://spring.io/projects/spring-boot
- **Source**: https://github.com/spring-projects/spring-boot

### org.glassfish.jaxb:jaxb-runtime:2.3.4
- **License**: Eclipse Distribution License 1.0 / Eclipse Public License 2.0
- **Homepage**: https://eclipse-ee4j.github.io/jaxb-ri/

### jakarta.xml.bind:jakarta.xml.bind-api:2.3.3
- **License**: Eclipse Distribution License 1.0 / Eclipse Public License 2.0
- **Homepage**: https://eclipse-ee4j.github.io/jaxb-ri/

### io.springfox:springfox-swagger2:2.9.2
- **License**: Apache License 2.0
- **Homepage**: https://springfox.github.io/springfox/
- **Source**: https://github.com/springfox/springfox

### io.springfox:springfox-swagger-ui:2.9.2
- **License**: Apache License 2.0
- **Homepage**: https://springfox.github.io/springfox/
- **Source**: https://github.com/springfox/springfox

### org.projectlombok:lombok
- **License**: MIT License
- **Homepage**: https://projectlombok.org
- **Source**: https://github.com/projectlombok/lombok

### com.google.cloud:google-cloud-pubsub:1.115.1
- **License**: Apache License 2.0
- **Homepage**: https://cloud.google.com/pubsub
- **Source**: https://github.com/googleapis/java-pubsub

### com.google.api:api-common:2.21.0
- **License**: BSD 3-Clause License
- **Source**: https://github.com/googleapis/api-common-java

### org.json:json:20211205
- **License**: JSON License (`The Software shall be used for Good, not Evil.`)
  > Note: The JSON License is considered non-free by FSF/OSI. This dependency is used only for
  > internal parsing of SAT catalog responses and is not distributed to end users as a library.
- **Homepage**: https://www.json.org
- **Source**: https://github.com/stleary/JSON-java

### ca.juliusdavies:not-yet-commons-ssl:0.3.11
- **License**: Apache License 2.0
- **Source**: https://juliusdavies.ca/commons-ssl/

### com.thoughtworks.xstream:xstream:1.4.21
- **License**: BSD 3-Clause License
- **Homepage**: https://x-stream.github.io
- **Source**: https://github.com/x-stream/xstream

### org.apache.tomcat.embed:tomcat-embed-core:9.0.99
- **License**: Apache License 2.0
- **Homepage**: https://tomcat.apache.org
- **Source**: https://github.com/apache/tomcat

---

## Test-Scope Dependencies (not distributed)

### org.springframework.boot:spring-boot-starter-test
- **License**: Apache License 2.0

### junit:junit
- **License**: Eclipse Public License 1.0
- **Source**: https://junit.org/junit4/

---

## License Compatibility Note

All dependencies are compatible with AGPL-3.0:
- Apache 2.0, BSD, MIT, EDL/EPL-2.0 — permissive licenses; compatible as inputs to AGPL-3.0
  works per FSF guidance: https://www.gnu.org/licenses/license-compatibility.html
- `com.itextpdf:itextpdf` — AGPL-3.0 with Section 7 Additional Terms; directly compatible
- `org.json` JSON License — used internally only; not sublicensed or redistributed standalone

> Generated: 2026-04-29
