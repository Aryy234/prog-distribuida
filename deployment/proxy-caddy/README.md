# Comandos Caddy

## Primero descargar Caddy desde la pagina oficial

## Configurar aprobar permisos
chmod +x caddy_linux_amd64

## Validar configuracion
./caddy validate --config Caddyfile

## Ejecutar
./caddy run --config Caddyfile


# Balanceador de cargar Dinamico Traefik
Descagar https://github.com/traefik/traefik
o https://github.com/traefik/traefik/releases/tag/v3.8.0 el
traefik_v3.8.0_linux_amd64.tar.gz 

## Vesrsion
./traefik version

## Ejecutar
sudo ./traefik -api.insecure=true

