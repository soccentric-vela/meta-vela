# meta-vela

## Overview

meta-vela is the Yocto layer for Vela on Qualcomm Snapdragon (Scarthgap). It holds the image recipes, package groups, board support and SWUpdate configuration.

## How it fits

![How meta-vela fits in](docs/diagrams/system.drawio.svg)

Its recipes build Vela-HAL, Vela-Client and Vela-Configuration from source. Vela-OS includes this layer through its kas configuration to build the images.

## Getting started

See [Getting started](docs/getting-started.md).
The earlier README is kept in [docs/overview.md](docs/overview.md).

## License

Dual licensed: AGPL-3.0-only (see [LICENSE](LICENSE)), or a production license for closed-source products (contact info@soccentric.com). Third-party code keeps its own license.
