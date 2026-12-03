import importlib.util
import json
from pathlib import Path
import tempfile
import unittest

spec = importlib.util.spec_from_file_location("backendcheck", Path(__file__).resolve().parents[1] / "verificar_backend_push.py")
check = importlib.util.module_from_spec(spec)
spec.loader.exec_module(check)


class SharedBackendGuardTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        base = Path(self.temp.name)
        self.root = base / "android"
        self.backend = base / "backend"
        (self.root / "parity").mkdir(parents=True)
        (self.root / "app").mkdir()
        (self.backend / "rutautp_backend").mkdir(parents=True)
        (self.backend / "tests").mkdir()
        manifest = {"schemaVersion": 2, "backend": "../backend", "contracts": ["tests/push-contract.json"],
                    "requiredFiles": ["rutautp_backend/push_config.py"], "minimumBackendTests": 1,
                    "requiredTestModules": ["tests.test_fcm_integration"]}
        (self.root / "parity/backend-push.json").write_text(json.dumps(manifest), encoding="utf-8")
        (self.root / "app/build.gradle.kts").write_text('applicationId = "com.example.app"\n', encoding="utf-8")
        self.config = self.backend / "rutautp_backend/push_config.py"
        self.config.write_text('    fcm_package: str = "com.example.app"\n', encoding="utf-8")
        (self.backend / "tests/push-contract.json").write_text("{}", encoding="utf-8")
        self.report = self.root / "app/build/reports/parity/backend-push-tests.xml"

    def write_report(self, body):
        self.report.parent.mkdir(parents=True, exist_ok=True)
        self.report.write_text(body, encoding="utf-8")

    def test_backend_and_tests_never_claim_real_delivery(self):
        result = check.verify(self.root)
        self.assertFalse(result["realDeliveryVerified"])
        self.assertFalse(result["deployed"])
        self.write_report('<testsuites><testsuite tests="1"><testcase classname="tests.test_fcm_integration.TestX"/></testsuite></testsuites>')
        self.assertTrue(check.verify(self.root, True)["testsVerified"])

    def test_another_authorized_package_does_not_pass(self):
        self.config.write_text('    fcm_package: str = "otra.app"\n', encoding="utf-8")
        with self.assertRaisesRegex(ValueError, "paquete"):
            check.verify(self.root)

    def test_missing_contract_does_not_pass(self):
        (self.backend / "tests/push-contract.json").unlink()
        with self.assertRaisesRegex(ValueError, "Falta"):
            check.verify(self.root)

    def test_missing_or_failed_results_never_pass(self):
        with self.assertRaises(OSError):
            check.verify(self.root, True)
        self.write_report('<testsuite tests="1"><testcase classname="tests.test_fcm_integration"><skipped/></testcase></testsuite>')
        with self.assertRaisesRegex(ValueError, "omitidas"):
            check.verify(self.root, True)

    def test_missing_module_does_not_pass(self):
        self.write_report('<testsuite tests="1"><testcase classname="tests.test_fcm_integration_extra"/></testsuite>')
        with self.assertRaisesRegex(ValueError, "Faltan pruebas"):
            check.verify(self.root, True)
