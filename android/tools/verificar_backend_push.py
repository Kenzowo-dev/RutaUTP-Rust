"""Comprueba el backend compartido que usa Android y sus pruebas; no acredita entrega remota.

Desde la integración en RutaUTP-Rust, FCM y los contratos viven en `../backend`
(el mismo servidor que usa iOS). Este verificador ya no compara copias: exige
que el backend del repositorio tenga los proveedores y contratos, que autorice
por defecto el paquete de esta app y, con --require-results, que las pruebas de
push, quorum y contrato con Kotlin hayan pasado sin omisiones.
"""
import argparse
import json
import re
from pathlib import Path
import xml.etree.ElementTree as ET


def verify(root, require_results=False):
    root = Path(root).resolve()
    manifest = json.loads((root / "parity/backend-push.json").read_text(encoding="utf-8"))
    backend = (root / manifest["backend"]).resolve()
    if not (backend / "rutautp_backend").is_dir():
        raise ValueError("No se encontró el backend compartido en " + manifest["backend"])
    for name in manifest["requiredFiles"] + manifest["contracts"]:
        if not (backend / name).is_file():
            raise ValueError("Falta en el backend compartido: " + name)
    gradle = (root / "app/build.gradle.kts").read_text(encoding="utf-8")
    application = re.search(r'applicationId\s*=\s*"([^"]+)"', gradle)
    config = (backend / "rutautp_backend/push_config.py").read_text(encoding="utf-8")
    package = re.search(r'fcm_package:\s*str\s*=\s*"([^"]+)"', config)
    if not application or not package or application[1] != package[1]:
        raise ValueError("El backend no autoriza por defecto el paquete de esta app")
    report = {"backend": manifest["backend"], "packageVerified": True, "applicationId": application[1],
              "testsVerified": False, "deployed": False, "realDeliveryVerified": False}
    if require_results:
        path = root / "app/build/reports/parity/backend-push-tests.xml"
        xml = ET.parse(path).getroot()
        suites = [xml] if xml.tag == "testsuite" else list(xml.iter("testsuite"))
        cases = [case for suite in suites for case in suite.findall("testcase")]
        if not suites or sum(int(s.get("tests", "0")) for s in suites) != len(cases):
            raise ValueError("Conteo de pruebas del backend inconsistente")
        if any(int(s.get(k, "0")) for s in suites for k in ("errors", "failures", "skipped")) or any(
            case.find(tag) is not None for case in cases for tag in ("failure", "error", "skipped")):
            raise ValueError("Hay pruebas fallidas u omitidas del backend")
        if len(cases) < manifest["minimumBackendTests"]:
            raise ValueError("Faltan pruebas de integración del backend")
        classes = {case.get("classname") or "" for case in cases}
        missing = [m for m in manifest["requiredTestModules"]
                   if not any(c == m or c.startswith(m + ".") for c in classes)]
        if missing:
            raise ValueError("Faltan pruebas de APNs, quorum, FCM o contrato: " + ", ".join(missing))
        report.update(testsVerified=True, tests=len(cases))
    return report


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--require-results", action="store_true")
    args = parser.parse_args()
    root = Path(__file__).resolve().parents[1]
    try:
        report = verify(root, args.require_results)
        target = root / "app/build/reports/parity/backend-push-check.json"
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
        print("Backend compartido verificado; pruebas comprobadas: " + str(report["testsVerified"]) +
              "; despliegue y entrega real pendientes")
        return 0
    except (ValueError, OSError, ET.ParseError) as error:
        print("Error al comprobar el backend compartido: " + str(error))
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
