# meta-vela

Yocto layer for Vela on Qualcomm QCS6490 (RB3 Gen 2).

Vela-OS adds this layer to its build to create flashable Linux images and update packages. The layer holds the image recipes, board changes, system services and update scripts. Most users should build through [Vela-OS](https://github.com/soccentric-vela/Vela-OS) and come here to change what goes into an image.

## Features

- Production, validation and 20 market-specific images
- A fix for the RB3 Gen 2 firmware recipe, whose licence link is broken
- Boot through UEFI and systemd-boot
- SWUpdate A/B updates with signed packages
- Network setup with systemd-networkd and Wi-Fi
- Boot log capture and disk usage checks

## Status

Known gaps:

- **No results recorded.** No build, boot or update result for this layer on real hardware is recorded here. Treat images as development builds.
- **Instrumentation is not in the image.** The layer has no recipe for it. Vela-OS takes the recipe from Vela-Instrumentation, which does not list this board as compatible.
- **Builds are not reproducible.** The Vela-HAL, Vela-Client and WebConfig recipes follow the latest commit of their branch, so two builds can use different sources.
- **The extra kernel settings are not used.** `recipes-kernel/linux/files/vela-base.cfg` is present, but no recipe applies it.

## Requirements

| Item | Value |
|---|---|
| Yocto series | `scarthgap` |
| Layers needed | `core`, `qcom`, `openembedded-layer`, `networking-layer`, `swupdate` |
| Yocto machine | `qcom-armv8a` |
| Layer priority | 10 |

The names are the ones in `conf/layer.conf`. Vela-OS fetches all of these layers for you.

## Quick start

You need a Linux host with Docker, GNU Make, Git and curl. A Yocto build can take 100 GB of disk space or more and some hours.

```bash
git clone https://github.com/soccentric-vela/Vela-OS.git
cd Vela-OS
make setup
make build vela
```

Find your card or disk with `lsblk`, then write the image to it. **This erases the device.**

```bash
make flash vela DEVICE=/dev/sdX
```

To work on the layer itself, clone it:

```bash
git clone https://github.com/soccentric-vela/meta-vela.git
```

Vela-OS checks the layer out to `meta/meta-vela`, as set in its `kas/repos/meta-vela.yaml`. That file follows `master`.

## Images

| Image | Use |
|---|---|
| `vela-image` | Base system with Vela-HAL and Vela-Client; the other images build on it |
| `vela-image-production` | For products: Vela-HAL and WebConfig, without Vela-Client |
| `vela-image-ivv` | Production plus Vela-Client, for verification and validation |

There are 20 more images for specific markets, such as `vela-image-robotics` and `vela-image-medical`. They are all in `recipes-core/images/`. They keep the validation client by default, and add compilers and debugging tools, so do not use them as they are for products.

Vela-OS builds the production and validation images by default.

### Logging in

The `vela` account is locked and has no password. Add an SSH key to log in.

### Disk layout

- `wic/sdimage-qcom.wks`: selected by Vela-OS

| Label | Size | Purpose |
|---|---|---|
| `boot` | 512 MiB | EFI partition with systemd-boot, kernel and device tree |
| `rootfs-a` | 8 GiB | System slot A |
| `rootfs-b` | 8 GiB | System slot B |
| `home` | 512 MiB | User data, kept by updates |

## Updates

1. `pre-install.sh` finds the inactive slot and backs up `boot.img` and the device tree.
2. SWUpdate writes the new system to that slot.
3. `post-install.sh` updates `/boot/loader/loader.conf` and allows three boot tries.
4. After the reboot, `swupdate-bootcheck` checks the boot files and confirms the slot, or restores the backups.

Build an update package with `make swu vela` in Vela-OS. Its README explains signing keys. Never commit a private key.

## Configuration

WebConfig listens on port 8443 and, without encryption, on port 80. Change this in `recipes-apps/webconfig/files/webconfigd.env`.

Wi-Fi is not configured by default. Add your network in `recipes-connectivity/vela-connectivity/files/wpa_supplicant-wlan0.conf`.

## Commands

These run in this repository:

| Command | Purpose |
|---|---|
| `make help` | List the targets |
| `make ci` | Run `bootstrap.sh`, which runs the stages in `.basecamp.yml` |

`make build`, `make clean`, `make setup`, `make test` and `make lint` only print a message.

## Testing

This layer has no automated tests. Build an image in Vela-OS, then check boot, login, network, update and rollback on your board.

## Repository layout

| Path | Contents |
|---|---|
| `conf/` | Layer configuration |
| `recipes-apps/` | WebConfig and application recipes |
| `recipes-bsp/` | Board support, HAL and client recipes |
| `recipes-connectivity/` | Network setup |
| `recipes-core/` | Images, package groups and system services |
| `recipes-kernel/` | Kernel settings and patches |
| `recipes-support/` | Support libraries and SWUpdate build settings |
| `recipes-swupdate/` | Update configuration and boot checks for the device |
| `swupdate/` | Update package description and install scripts |
| `wic/` | Disk layouts |
| `docs/` | Overview, getting started, system diagram |

## How it fits

![How meta-vela fits in](docs/diagrams/system.drawio.svg)

Its recipes build Vela-HAL, Vela-Client and Vela-Configuration from source. Vela-OS includes this layer through its kas configuration to build the images.

## Documentation

- [Overview](docs/overview.md)
- [Getting started](docs/getting-started.md)
- [Changelog](CHANGELOG.md)

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Report security problems as described in [SECURITY.md](SECURITY.md).

## License

Dual licensed: AGPL-3.0-only ([LICENSE](LICENSE)) or a [proprietary license](LICENSE-PROPRIETARY.md). Third-party code keeps its own license.
