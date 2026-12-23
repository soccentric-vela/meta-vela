SUMMARY = "Vela OS production image"
DESCRIPTION = "Vela platform base with HAL, WebConfig and Instrumentation (where the board supports it). No validation client."
LICENSE = "AGPL-3.0-only"

VELA_VALIDATION_PACKAGES = ""

require recipes-core/images/vela-image.bb

IMAGE_INSTALL:append = " \
    vela-hal \
    webconfigd webconfig-static webconfig-schemas webconfig-manifest \
"
