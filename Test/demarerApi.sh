#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(cd -- "$SCRIPT_DIR/.." && pwd)"
API_DIR="$PROJECT_DIR/Framework/patients/api"

export PATIENTS_DB_DSN="${PATIENTS_DB_DSN:-mysql:host=127.0.0.1;dbname=gestion_patient;charset=utf8mb4}"
export PATIENTS_DB_USER="${PATIENTS_DB_USER:-root}"
export PATIENTS_DB_PASSWORD="${PATIENTS_DB_PASSWORD:-}"
export PATIENTS_API_KEY="${PATIENTS_API_KEY:-patients-local}"

if [[ -z "${PATIENTS_QR_BASE_URL:-}" ]]; then
    echo "Définissez l'URL joignable par le téléphone avant de démarrer l'API."
    echo "Exemple : PATIENTS_QR_BASE_URL='http://192.168.1.15:8000/qr/patient' ./Test/demarerApi.sh"
    exit 2
fi
export PATIENTS_QR_BASE_URL

if [[ ! -f "$API_DIR/router.php" || ! -f "$API_DIR/index.php" ]]; then
    echo "API PHP introuvable : $API_DIR" >&2
    exit 1
fi

printf 'API PHP : http://localhost:8000\n'
printf 'Base : %s (utilisateur MySQL: %s)\n' "$PATIENTS_DB_DSN" "$PATIENTS_DB_USER"
printf 'Laissez ce terminal ouvert pendant l’utilisation de l’application.\n'
exec php -S 0.0.0.0:8000 -t "$API_DIR" "$API_DIR/router.php"

# On lance l api par : PATIENTS_QR_BASE_URL='http://192.168.43.20:8000/qr/patient' ./demarerApi.sh




