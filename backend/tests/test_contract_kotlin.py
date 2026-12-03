"""Contrato entre el servidor Python y el cliente Android (Kotlin).

Equivalente de `test_contract.py` y `test_topics.py` para la app de `android/`.
Lee el código Kotlin real y lo compara con lo que el backend produce y consume.
Igual que con Swift, un archivo movido hace fallar la prueba en vez de saltarla:
un contrato sin verificar es indistinguible de uno roto.
"""

from __future__ import annotations

import csv
import json
import re
from pathlib import Path

import pytest

from rutautp_backend.config import Config
from rutautp_backend.gtfs import parse_short_name
from rutautp_backend.models import OBSERVATION_FIELDS, EstimatedVehicle
from rutautp_backend.occupancy import REPORT_TOPIC as OCCUPANCY_REPORT_TOPIC
from rutautp_backend.occupancy import SNAPSHOT_TOPIC as OCCUPANCY_SNAPSHOT_TOPIC
from rutautp_backend.push_config import PushConfig
from rutautp_backend.push_service import REGISTER_TOPIC
from rutautp_backend.route_changes import REPORT_TOPIC as CHANGES_REPORT_TOPIC
from rutautp_backend.route_changes import SNAPSHOT_TOPIC as CHANGES_SNAPSHOT_TOPIC
from rutautp_backend.simulation_ingress import SIMULATION_CONTROL_TOPIC

REPO_ROOT = Path(__file__).resolve().parents[2]
ANDROID_APP = REPO_ROOT / "android/app"
KOTLIN = ANDROID_APP / "src/main/java/com/example/rutautpnative"
TRACKING = KOTLIN / "data/tracking"

VEHICLE_RECEPTION = TRACKING / "VehicleReception.kt"
OBSERVATION_PUBLISHER = TRACKING / "MQTTObservationPublisher.kt"
TRACKING_PROVIDER = TRACKING / "MQTTTrackingProvider.kt"
ROUTE_CHANGES = TRACKING / "RouteChangesService.kt"
OCCUPANCY = TRACKING / "OccupancyService.kt"
PUSH = KOTLIN / "data/notificaciones/PushRutasService.kt"
GRADLE = ANDROID_APP / "build.gradle.kts"
LINEA_CONTRACT = Path(__file__).with_name("linea-contract.json")


def kotlin_source(path: Path) -> str:
    if not path.is_file():
        pytest.fail(f"no se encontró {path}: el contrato Android no puede saltarse")
    return re.sub(r"//[^\n]*", "", path.read_text(encoding="utf-8"))


def kotlin_set(source: str, name: str) -> set[str]:
    match = re.search(rf"\bval {name}\s*=\s*setOf\(([^)]*)\)", source)
    assert match is not None, f"el contrato Kotlin dejó de declarar `{name}`"
    return set(re.findall(r'"([^"]+)"', match[1]))


def kotlin_topics(path: Path) -> set[str]:
    """Tópicos literales; `${...}` y `$x` pasan a ser un nivel `+`."""
    topics = set(re.findall(r'"(rutautp/[^"]*)"', kotlin_source(path)))
    return {re.sub(r"\$\{[^}]*\}|\$\w+", "+", topic) for topic in topics}


def vehicle() -> EstimatedVehicle:
    return EstimatedVehicle(vehicle_id="17350695-01", route_id="17350695", linea="C-01",
                            lat=-8.1, lon=-79.03, speed=8.0, heading=90.0,
                            timestamp=1_700_000_000.0, last_seen=1_700_000_000.0)


class TestPosicionesVehiculares:
    def test_el_legado_v1_coincide_con_la_base_kotlin(self):
        base = kotlin_set(kotlin_source(VEHICLE_RECEPTION), "base")
        assert set(vehicle().to_vehicle_position()) == base

    def test_v2_coincide_con_base_y_metadatos_kotlin(self):
        from rutautp_backend.simulation_models import DataOrigin, SourceContext

        source = kotlin_source(VEHICLE_RECEPTION)
        esperadas = kotlin_set(source, "base") | kotlin_set(source, "metadata")
        payload = vehicle().to_vehicle_position_v2(SourceContext(DataOrigin.OBSERVED))
        assert set(payload) == esperadas

    def test_v3_anade_las_claves_de_ocupacion_que_acepta_kotlin(self):
        source = kotlin_source(VEHICLE_RECEPTION)
        assert re.search(r'version == 3\) setOf\("scenarioOccupancy", "occupancyScriptVersion"\)', source)
        schema = json.loads((REPO_ROOT / "backend/simulation/schemas/vehicle-position-v3.schema.json")
                            .read_text(encoding="utf-8"))
        extra = set(schema["required"]) - kotlin_set(source, "base") - kotlin_set(source, "metadata")
        assert extra == {"scenarioOccupancy", "occupancyScriptVersion"}


class TestObservaciones:
    def test_los_campos_serializados_coinciden_con_el_backend(self):
        source = kotlin_source(OBSERVATION_PUBLISHER)
        body = source.split("data class PayloadObservacion(", 1)[1].split("\n    )", 1)[0]
        assert set(re.findall(r'@SerialName\("(\w+)"\)', body)) == set(OBSERVATION_FIELDS)


class TestTopicos:
    def test_publica_observaciones_en_el_filtro_del_backend(self):
        assert kotlin_topics(OBSERVATION_PUBLISHER) == {Config().observations_topic}

    def test_consume_posiciones_y_control_que_publica_el_backend(self):
        assert f"{Config().vehicles_topic_prefix}/+/posicion" in kotlin_topics(TRACKING_PROVIDER)
        assert SIMULATION_CONTROL_TOPIC in kotlin_topics(VEHICLE_RECEPTION)

    @pytest.mark.parametrize("path, report, snapshot, kind", [
        (ROUTE_CHANGES, CHANGES_REPORT_TOPIC, CHANGES_SNAPSHOT_TOPIC, "cambios"),
        (OCCUPANCY, OCCUPANCY_REPORT_TOPIC, OCCUPANCY_SNAPSHOT_TOPIC, "ocupacion"),
    ])
    def test_reportes_recibos_y_estado(self, path, report, snapshot, kind):
        assert kotlin_topics(path) == {report, snapshot, f"rutautp/{kind}/+/recibo"}

    def test_registro_y_recibo_de_avisos(self):
        assert kotlin_topics(PUSH) == {REGISTER_TOPIC, "rutautp/notificaciones/+/recibo"}


class TestAvisos:
    def test_el_paquete_autorizado_por_defecto_es_el_de_la_app(self):
        gradle = GRADLE.read_text(encoding="utf-8") if GRADLE.is_file() else pytest.fail(f"falta {GRADLE}")
        application = re.search(r'applicationId\s*=\s*"([^"]+)"', gradle)
        assert application is not None
        assert PushConfig.fcm_package == application[1]


class TestLinea:
    """El backend rechaza con LINE_MISMATCH toda observación cuya `linea` no sea la suya.

    `linea-contract.json` fija el resultado de `parse_short_name` para cada ruta del
    feed; la prueba Kotlin `LineaContratoServidorTest` exige el mismo resultado al
    parser de Android. Si cambia el feed, regenerar el archivo con el parser del backend.
    """

    def test_el_fixture_corresponde_al_feed_y_al_parser_del_backend(self):
        contract = json.loads(LINEA_CONTRACT.read_text(encoding="utf-8"))
        with (REPO_ROOT / "gtfs/routes.txt").open(encoding="utf-8-sig", newline="") as handle:
            rows = list(csv.DictReader(handle))
        esperado = sorted(
            ({"routeId": r["route_id"], "shortName": r["route_short_name"],
              "linea": parse_short_name(r["route_short_name"])[0],
              "variante": parse_short_name(r["route_short_name"])[1]} for r in rows),
            key=lambda item: item["routeId"])
        assert contract["routes"] == esperado

    def test_la_prueba_kotlin_lee_este_fixture(self):
        test = ANDROID_APP / "src/test/java/com/example/rutautpnative/LineaContratoServidorTest.kt"
        assert "linea-contract.json" in kotlin_source(test)
