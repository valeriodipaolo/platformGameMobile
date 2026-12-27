#!/bin/sh
# phone.sh prefisso livello z x comandi fotogramma... : fotografie dal vero GlRenderer dell'app (vedi tools/phone). CLASSI = dove stanno le classi già compilate, L = "larghezza altezza".
cd "$(dirname "$0")/.."; C=${CLASSI:-build/preview/classes}; P=build/phone; mkdir -p $P; O=$1; shift; I=$1; Z=$2; X=$3; S=$4; shift 4
javac -nowarn -cp "$C" -d $P $(find tools/phone -name '*.java') app/src/main/java/com/valeriodipaolo/platformgame/GlRenderer.java 2>&1 | grep -A3 error
B=$(mktemp); java -Xmx3g -cp "$P:$C" com.valeriodipaolo.platformgame.PhoneDump $B $I $Z $X ${L:-1000 440} "$S" "$@" 2>&1 | grep -v "Picked up"
EGL_PLATFORM=surfaceless python3 tools/phone_replay.py $B $O; R=$?; rm -f $B; exit $R
