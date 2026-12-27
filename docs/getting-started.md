# Getting started

## Prerequisites

- A Yocto Scarthgap build with the `core`, `qcom`, `openembedded-layer`, `networking-layer` and `swupdate` layers (see `conf/layer.conf`); Vela-OS provides this

## Build

This repository has no build step of its own; `make build` prints a message saying so. The layer is built from Vela-OS:

```sh
# in Vela-OS
make image
```

## Run

Not applicable: a layer does not run by itself. Flash the image built by Vela-OS.

## Test

Not applicable: the repository defines no tests.

## Troubleshooting

No known issues recorded.
