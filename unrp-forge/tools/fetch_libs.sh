#!/usr/bin/env bash
# Download the development libraries into libs/ and verify their checksums.
set -euo pipefail
cd "$(dirname "$0")/../libs"
get() { curl -fsSL --retry 4 --retry-all-errors --max-time 120 -o "$1" "https://cdn.modrinth.com/data/$2"; }
get 'palladium-4.5.10+1.20.1-forge.jar' 'lt2zd42r/versions/aqNx175c/palladium-4.5.10%2B1.20.1-forge.jar' & a=$!
get 'architectury-9.2.14-forge.jar' 'lhGA9TYQ/versions/1MKTLiiG/architectury-9.2.14-forge.jar' & b=$!
get 'geckolib-forge-1.20.1-4.8.4.jar' '8BmcQJ2H/versions/aC5KMoNg/geckolib-forge-1.20.1-4.8.4.jar' & c=$!
wait $a; wait $b; wait $c
# These two libraries are embedded in Palladium.
unzip -ojq 'palladium-4.5.10+1.20.1-forge.jar' \
  'META-INF/jars/palladiumcore-forge-1.0.1+1.20.1-forge.jar' \
  'META-INF/jars/player-animation-lib-forge-1.0.2-rc1+1.20.jar'
sha256sum -c <<'SUMS'
218b471d0b8a1f6cda14cfc1beb9eeb0df54304500acc6c5613d9b88ec65d9af  architectury-9.2.14-forge.jar
4518779a31b6c2abb92c98b5ad17ef3d60177df68626bfc86c44de2764913c2b  geckolib-forge-1.20.1-4.8.4.jar
777588cd42695eaa4675a97e9d9c5d9ab108f39d977ffcdaecddff3a73914021  palladium-4.5.10+1.20.1-forge.jar
6a5fb2fd991792494a5ec79cdee3d3fe935633d9a05743abb1bd08f8b30c91bd  palladiumcore-forge-1.0.1+1.20.1-forge.jar
456c77d65cd78dba9f041a91dc3ea77c6e5065f52f0b1b4e4a72dd514bb3a9c7  player-animation-lib-forge-1.0.2-rc1+1.20.jar
SUMS
