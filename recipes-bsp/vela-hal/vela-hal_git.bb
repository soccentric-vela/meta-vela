SUMMARY = "Vela Hardware Abstraction Layer"
DESCRIPTION = "HAL library for the Vela platform (Qualcomm QCS6490), \
providing hardware abstraction interfaces."
HOMEPAGE = "https://github.com/soccentric-vela/Vela-HAL"
LICENSE = "AGPL-3.0-only"
# Upstream is AGPL-3.0-only; BitBake uses the common AGPL license text. BitBake requires
# a LIC_FILES_CHKSUM entry. We point at a stable local file.
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/AGPL-3.0-only;md5=73f1eb20517c55bf9493b7dd6e480788"

# NB: the Vela-HAL *main* branch is only a README stub.  The real product
# code (CMake project + protos + tests) lives on the `develop` branch, so we
# must build from `develop`.
SRC_URI = " \
    git://github.com/soccentric-vela/Vela-HAL.git;protocol=https;branch=master \
    file://0001-protos-fallback-grpc_cpp_plugin-for-cross.patch \
    file://security.md \
"
SRCREV = "${AUTOREV}"

PV = "1.0+git${SRCPV}"
S = "${WORKDIR}/git"

inherit cmake

DEPENDS = "protobuf protobuf-native grpc grpc-native abseil-cpp googletest pkgconfig-native"

OECMAKE_SOURCEPATH = "${S}"
OECMAKE_EXTRA_OECMAKE = "-DGRPC_CPP_PLUGIN=${STAGING_BINDIR_NATIVE}/grpc_cpp_plugin"

CXXFLAGS:append = " -Wno-error=unused-result"
LDFLAGS:append = " -Wl,--copy-dt-needed-entries"

do_install() {
    install -d ${D}${libdir}
    find ${B}/lib -maxdepth 1 -name "*.so*" -exec install -m 0755 {} ${D}${libdir}/ \;
    find ${B}/lib -maxdepth 1 -name "*.a" -exec install -m 0644 {} ${D}${libdir}/ \;

    install -d ${D}${bindir}
    find ${B}/bin -maxdepth 1 -type f -exec install -m 0755 {} ${D}${bindir}/ \;

    install -d ${D}${includedir}/${PN}
    find ${S}/src -name "*.h" -o -name "*.hpp" | while read f; do
        install -m 0644 "$f" ${D}${includedir}/${PN}/
    done

    install -d ${D}${docdir}/${PN}
    install -m 0644 ${WORKDIR}/security.md ${D}${docdir}/${PN}/security.md
}

FILES:${PN}      += "${libdir}/*.so"
FILES:${PN}-dev  = "${includedir} ${libdir}/cmake ${libdir}/pkgconfig ${datadir}/cmake ${datadir}/${BPN}"
INSANE_SKIP:${PN} += "dev-so"

PRIVATE_LIBS = "libvela-hal*.so"
