import json
import os
import subprocess
from pathlib import Path
from google import genai

report_path = Path("trivy-report/trivy-sbom-report.json")
if not report_path.exists():
    print("Sin reporte JSON de Trivy; omitiendo resumen IA.")
    raise SystemExit(0)

data = json.loads(report_path.read_text(encoding="utf-8"))
pom_excerpt = Path("pom.xml").read_text(encoding="utf-8")[:4000] if Path("pom.xml").exists() else ""

payload = json.dumps(data)[:12000]

api_key = os.environ.get("GEMINI_API_KEY", "").strip()
if not api_key:
    print("GEMINI_API_KEY no configurada; se omite el resumen de IA.")
    raise SystemExit(0)

client = genai.Client(api_key=api_key)

prompt = f"""
Eres un revisor técnico de AppSec para un proyecto Java/Spring Boot con Maven.
Resume hallazgos CRITICAL/HIGH del reporte y propón mitigaciones concretas (priorizando
actualizar el BOM o propiedades de Spring Boot antes de forzar versiones transitivas).
Indica explícitamente si una versión requiere verificación manual.

pom.xml (extracto):
{pom_excerpt}

Reporte (extracto):
{payload}
"""

model_name = os.environ.get("GEMINI_MODEL", "gemini-3.5-flash-lite").strip() or "gemini-3.5-flash-lite"
response = client.models.generate_content(
    model=model_name,
    contents=prompt,
)

body = f"### Vulnerability Assistant (borrador IA — requiere validación)\n\n{response.text}"
repo = os.environ["REPO"]
pr = os.environ["PR_NUMBER"]

subprocess.run(
    ["gh", "pr", "comment", pr, "--repo", repo, "--body", body],
    check=False,
)
