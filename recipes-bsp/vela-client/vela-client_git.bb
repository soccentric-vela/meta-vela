SUMMARY = "Vela Client — gRPC daemon for IV&V hardware validation"
DESCRIPTION = "Daemon that streams HAL results to the Vela server and exposes \
the HAL service. Built against the Vela-HAL sources (sibling checkout \
at ../Vela-HAL, as the upstream CMake expects)."
HOMEPAGE = "https://github.com/soccentric-vela/Vela-Client"
LICENSE = "AGPL-3.0-only"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/AGPL-3.0-only;md5=73f1eb20517c55bf9493b7dd6e480788"

SRC_URI = " \
    git://github.com/soccentric-vela/Vela-Client.git;protocol=https;branch=master;name=client;destsuffix=Vela-Client \
    git://github.com/soccentric-vela/Vela-HAL.git;protocol=https;branch=master;name=hal;destsuffix=Vela-HAL \
"
SRCREV_client = "${AUTOREV}"
# Client and HAL both follow master; the Client's protos must match the HAL's.
SRCREV_hal = "${AUTOREV}"
SRCREV_FORMAT = "client_hal"

PV = "0.1.0+git${SRCPV}"
S = "${WORKDIR}/Vela-Client"

inherit cmake systemd pkgconfig

DEPENDS = "protobuf protobuf-native grpc grpc-native abseil-cpp spdlog tomlplusplus yaml-cpp sqlite3"

OECMAKE_SOURCEPATH = "${S}"
OECMAKE_EXTRA_OECMAKE = " \
    -DGRPC_CPP_PLUGIN=${STAGING_BINDIR_NATIVE}/grpc_cpp_plugin \
    -DPROTOC_EXECUTABLE=${STAGING_BINDIR_NATIVE}/protoc \
"

do_configure:prepend() {
    # Same workaround as vela-hal: use pkg-config for gRPC (the gRPC CMake
    # config re-includes protobuf and conflicts with the one already found).
    sed -i -e 's/find_package(gRPC CONFIG QUIET)/set(gRPC_FOUND FALSE)/' ${S}/CMakeLists.txt
    sed -i -e 's/find_package(gRPC CONFIG QUIET)/set(gRPC_FOUND FALSE)/' \
           -e 's/if(gRPC_FOUND)/if(FALSE)/' ${WORKDIR}/Vela-HAL/protos/CMakeLists.txt
}

CXXFLAGS:append = " -Wno-error=unused-result"
LDFLAGS:append = " -Wl,--copy-dt-needed-entries"

# The upstream unit runs as User=vela with StateDirectory=vela
SYSTEMD_SERVICE:${PN} = "vela-client.service"
SYSTEMD_AUTO_ENABLE:${PN} = "enable"

FILES:${PN} += " \
    ${sysconfdir}/vela \
    ${nonarch_libdir}/systemd/system/vela-client.service \
"
RDEPENDS:${PN} = "vela-hal"
