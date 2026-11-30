#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."

archivo_entorno="$HOME/.clinica-aura-local.env"
if [[ ! -r "$archivo_entorno" ]]; then
    echo "Falta $archivo_entorno. Configura las variables indicadas en backend/README.md." >&2
    exit 1
fi
source "$archivo_entorno"

exec 9>"${XDG_RUNTIME_DIR:-$HOME}/clinica-aura-mysql.lock"
flock 9

docker_listo() {
    "${motor[@]}" info >/dev/null 2>&1
}

motor=(docker)
if ! docker_listo; then
    motor=(docker --context desktop-linux)
fi

if ! docker_listo; then
    echo "Iniciando Docker Desktop..."
    systemctl --user start --no-block docker-desktop
    limite=$((SECONDS + 90))
    until docker_listo; do
        if ((SECONDS >= limite)); then
            echo "Docker no respondió. Revisa el estado de Docker Desktop." >&2
            exit 1
        fi
        sleep 2
    done
fi

"${motor[@]}" compose up -d --wait --wait-timeout 90 mysql
