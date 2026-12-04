deviceTypesCommon = require '@resin.io/device-types/common'
{ networkOptions, commonImg, instructions } = deviceTypesCommon

DONE_FLASHING  = 'After flashing is completed, please wait until the board is rebooted'
module.exports =
	version: 1
	slug: 'jetson-orin-nano-devkit-nvme-sb'
	name: 'Nvidia Jetson Orin Nano 8GB (SD) Devkit NVME Secure Boot variant'
	arch: 'aarch64'
	state: 'released'

	instructions: [
		DONE_FLASHING
	]

	gettingStartedLink:
		windows: 'https://docs.balena.io/jetson-orin-nano-devkit-nvme/nodejs/getting-started/#adding-your-first-device'
		osx: 'https://docs.balena.io/jetson-orin-nano-devkit-nvme/nodejs/getting-started/#adding-your-first-device'
		linux: 'https://docs.balena.io/jetson-orin-nano-devkit-nvme/nodejs/getting-started/#adding-your-first-device'

	supportsBlink: false

	yocto:
		machine: 'jetson-orin-nano-devkit-nvme-sb'
		image: 'balena-image-flasher'
		fstype: 'balenaos-img'
		version: 'yocto-scarthgap'
		deployArtifact: 'balena-image-flasher-jetson-orin-nano-devkit-nvme-sb.balenaos-img'
		deployRawArtifact: 'balena-image-jetson-orin-nano-devkit-nvme-sb.balenaos-img'
		compressed: true

	options: [ networkOptions.group ]

	configuration:
		config:
			partition:
				primary: 1
			path: '/config.json'

	initialization: commonImg.initialization
