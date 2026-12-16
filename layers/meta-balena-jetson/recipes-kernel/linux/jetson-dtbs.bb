FILESEXTRAPATHS:append := ":${THISDIR}/linux-noble-nvidia-tegra"

DESCRIPTION = "Package for deploying default and custom dtbs to the JP6 rootfs"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

# In Jetpack 6.2 and newer the nvidia-kernel-oot-dtb deploys all device-trees
do_install[depends] += " nvidia-kernel-oot-dtb:do_deploy "

inherit deploy

SEEED_DTBS = " \
    file://tegra234-j401-p3768-0000+p3767-0004-recomputer.dtb \
    file://tegra234-j401-p3768-0000+p3767-0004-recomputer-super.dtb \
    file://tegra234-j401-p3768-0000+p3767-0000-recomputer.dtb \
    file://tegra234-p3767-camera-p3768-imx219-dual-seeed.dtbo \
"

SRC_URI += " \
    file://tegra234-p3737-0000+p3701-0000-nv-spi.dtb \
    file://tegra234-p3768-0000+p3767-0005-nv-super-ths1-no-dma.dtb \
"

SRC_URI:jetson-orin-nano-seeed-j3010 += "${SEEED_DTBS}"

SRC_URI:jetson-orin-nx-seeed-j4012 += "${SEEED_DTBS}"

SRC_URI:append:forecr-dsb-ornx-orin-nano-8gb = " \
    file://forecr-dsb-ornx-lan/tegra234-p3768-0000+p3767-0003-nv.dtb \
    file://forecr-dsb-ornx-lan/tegra234-p3768-0000+p3767-0004-nv.dtb \
    file://forecr-dsb-ornx-lan/tegra234-p3768-0000+p3767-0003-nv-super.dtb \
"

SRC_URI:append:forecr-dsb-ornx-orin-nx-16gb = " \
    file://forecr-dsb-ornx-nx/tegra234-p3768-0000+p3767-0000-nv.dtb  \
    file://forecr-dsb-ornx-nx/tegra234-p3768-0000+p3767-0000-nv-super.dtb  \
    file://forecr-dsb-ornx-nx/tegra234-p3768-0000+p3767-0001-nv.dtb  \
    file://forecr-dsb-ornx-nx/tegra234-p3768-0000+p3767-0001-nv-super.dtb \
    file://forecr-dsb-ornx-nx/tegra234-p3767-camera-dsboard-ornx-imx219.dtbo \
    file://forecr-dsb-ornx-nx/tegra234-p3767-camera-dsboard-ornx-imx477.dtbo \
"

SRC_URI:append:jetson-agx-orin-devkit = " \
    file://avermedia-d315/tegra234-p3737-0000+p3701-0000-nv-d315.dtb \
    file://avermedia-d315/tegra234-p3737-0000+p3701-0004-nv-d315.dtb \
"

SRC_URI:append:jetson-agx-orin-devkit-64gb = " \
    file://avermedia-d315/tegra234-p3737-0000+p3701-0005-nv-d315.dtb \
"

DTBNAME = "${@os.path.basename(d.getVar('KERNEL_DEVICETREE', True).split()[0])}"

do_install() {
	install -d ${D}/boot/
	install -m 0644 "${DEPLOY_DIR_IMAGE}/devicetree/${DTBNAME}" "${D}/boot/${DTBNAME}"
}

do_install:append:jetson-agx-orin-devkit() {
	install -m 0644 "${UNPACKDIR}/tegra234-p3737-0000+p3701-0000-nv-spi.dtb" "${D}/boot/tegra234-p3737-0000+p3701-0000-nv-spi.dtb"
	install -m 0644 "${UNPACKDIR}/avermedia-d315/tegra234-p3737-0000+p3701-0000-nv-d315.dtb" "${D}/boot/tegra234-p3737-0000+p3701-0000-nv-d315.dtb"
	install -m 0644 "${UNPACKDIR}/avermedia-d315/tegra234-p3737-0000+p3701-0004-nv-d315.dtb" "${D}/boot/tegra234-p3737-0000+p3701-0004-nv-d315.dtb"
}

do_install:append:jetson-agx-orin-devkit-64gb() {
	install -m 0644 "${UNPACKDIR}/avermedia-d315/tegra234-p3737-0000+p3701-0005-nv-d315.dtb" "${D}/boot/tegra234-p3737-0000+p3701-0005-nv-d315.dtb"
}

# Forecr boards come with pre-built device trees.
# DTBNAME comes from the the machine config
do_install:forecr-dsb-ornx-orin-nano-8gb() {
	install -d ${D}/boot/
	install -m 0644 "${UNPACKDIR}/forecr-dsb-ornx-lan/${DTBNAME}" "${D}/boot/${DTBNAME}"
        install -m 0644 "${UNPACKDIR}/forecr-dsb-ornx-lan/tegra234-p3768-0000+p3767-0003-nv-super.dtb" "${D}/boot/tegra234-p3768-0000+p3767-0003-nv-super.dtb"
}

do_install:forecr-dsb-ornx-orin-nx-16gb() {
        install -d ${D}/boot/
        install -m 0644 "${UNPACKDIR}/forecr-dsb-ornx-nx/${DTBNAME}" "${D}/boot/${DTBNAME}"
        install -m 0644 "${UNPACKDIR}/forecr-dsb-ornx-nx/tegra234-p3768-0000+p3767-0000-nv-super.dtb" "${D}/boot/tegra234-p3768-0000+p3767-0000-nv-super.dtb"
	install -m 0644 "${UNPACKDIR}/forecr-dsb-ornx-nx/tegra234-p3767-camera-dsboard-ornx-imx477.dtbo" "${D}/boot/tegra234-p3767-camera-dsboard-ornx-imx477.dtbo"
	install -m 0644 "${UNPACKDIR}/forecr-dsb-ornx-nx/tegra234-p3767-camera-dsboard-ornx-imx219.dtbo" "${D}/boot/tegra234-p3767-camera-dsboard-ornx-imx219.dtbo"
}


do_install:append:jetson-orin-nano-devkit-nvme() {
	install -m 0644 "${DEPLOY_DIR_IMAGE}/devicetree/tegra234-p3768-0000+p3767-0005-nv.dtb" "${D}/boot/tegra234-p3768-0000+p3767-0005-nv.dtb"
	install -m 0644 "${DEPLOY_DIR_IMAGE}/devicetree/tegra234-p3768-0000+p3767-0003-nv.dtb" "${D}/boot/tegra234-p3768-0000+p3767-0003-nv.dtb"
	install -m 0644 "${DEPLOY_DIR_IMAGE}/devicetree/tegra234-p3768-0000+p3767-0003-nv-super.dtb" "${D}/boot/tegra234-p3768-0000+p3767-0003-nv-super.dtb"
	install -m 0644 "${UNPACKDIR}/tegra234-p3768-0000+p3767-0005-nv-super-ths1-no-dma.dtb" "${D}/boot/tegra234-p3768-0000+p3767-0005-nv-super-ths1-no-dma.dtb"
}

do_install:append:jetson-orin-nx-xavier-nx-devkit() {
        install -m 0644 "${DEPLOY_DIR_IMAGE}/devicetree/tegra234-p3768-0000+p3767-0000-nv.dtb" "${D}/boot/tegra234-p3768-0000+p3767-0000-nv.dtb"
}

do_install:append:jetson-orin-nano-seeed-j3010() {
	install -d ${D}/boot/devicetree/

	# Obtained from https://github.com/Seeed-Studio/Linux_for_Tegra.git - commit 8fed53ebf5d9cde953de5bb4b9d951e5803da9c7, branch r39.2.0
	install -m 0644 "${UNPACKDIR}/tegra234-j401-p3768-0000+p3767-0004-recomputer.dtb" "${D}/boot/tegra234-p3768-0000+p3767-0004-nv.dtb"
        # In Seeed Jetpack 7.2 39.2.0 there is no super dtb for kernel, only for bpmp
	install -m 0644 "${UNPACKDIR}/tegra234-j401-p3768-0000+p3767-0004-recomputer-super.dtb" "${D}/boot/tegra234-p3768-0000+p3767-0004-nv-super.dtb"
	install -m 0644 "${UNPACKDIR}/tegra234-p3767-camera-p3768-imx219-dual-seeed.dtbo" "${D}/boot/devicetree/tegra234-p3767-camera-p3768-imx219-dual-seeed.dtbo"
}

do_deploy() {
	cp ${DEPLOY_DIR_IMAGE}/devicetree/${DTBNAME} ${DEPLOY_DIR_IMAGE}/
}

deploy_seeed_dtbs() {
        cp ${UNPACKDIR}/tegra234-p3767-camera-p3768-imx219-dual-seeed.dtbo ${DEPLOY_DIR_IMAGE}/
        cp -r ${UNPACKDIR}/tegra234-j401-p3768-0000+p3767-000*-recomputer*dtb ${DEPLOY_DIR_IMAGE}/
}

do_deploy:append:jetson-orin-nano-seeed-j3010() {
	deploy_seeed_dtbs
}

do_deploy:append:jetson-orin-nx-seeed-j4012() {
	deploy_seeed_dtbs
}

do_install:append:jetson-orin-nx-seeed-j4012() {
	install -d ${D}/boot/devicetree/

        # Obtained from https://github.com/Seeed-Studio/Linux_for_Tegra.git - commit def3d7ff8fbb34cea0b6b43c89a7aae1872651ef, branch r36.4.4
        install -m 0644 "${UNPACKDIR}/tegra234-j401-p3768-0000+p3767-0000-recomputer.dtb" "${D}/boot/tegra234-p3768-0000+p3767-0000-nv.dtb"
        install -m 0644 "${UNPACKDIR}/tegra234-p3767-camera-p3768-imx219-dual-seeed.dtbo" "${D}/boot/devicetree/tegra234-p3767-camera-p3768-imx219-dual-seeed.dtbo"
}

FILES:${PN}:jetson-agx-orin-devkit += " \
	/boot/tegra234-p3737-0000+p3701-0000-nv.dtb \
	/boot/tegra234-p3737-0000+p3701-0000-nv-spi.dtb \
	/boot/tegra234-p3737-0000+p3701-0000-nv-d315.dtb \
	/boot/tegra234-p3737-0000+p3701-0004-nv-d315.dtb \
"

FILES:${PN}:jetson-orin-nx-xavier-nx-devkit += " \
	/boot/tegra234-p3768-0000+p3767-0000-nv.dtb \
	/boot/tegra234-p3768-0000+p3767-0000-nv-super.dtb \
"

FILES:${PN}:jetson-orin-nano-devkit-nvme += " \
	/boot/tegra234-p3768-0000+p3767-0005-nv.dtb \
	/boot/tegra234-p3768-0000+p3767-0005-nv-super.dtb \
	/boot/tegra234-p3768-0000+p3767-0005-nv-super-ths1-no-dma.dtb \
	/boot/tegra234-p3768-0000+p3767-0003-nv.dtb \
	/boot/tegra234-p3768-0000+p3767-0003-nv-super.dtb \
"

FILES:${PN}:jetson-orin-nano-4g-devkit += " \
        /boot/tegra234-p3768-0000+p3767-0004-nv.dtb \
        /boot/tegra234-p3768-0000+p3767-0004-nv-super.dtb \
"

FILES:${PN}:jetson-agx-orin-devkit-64gb += " \
	/boot/tegra234-p3737-0000+p3701-0005-nv.dtb \
	/boot/tegra234-p3737-0000+p3701-0005-nv-d315.dtb \
"

FILES:${PN}:forecr-dsb-ornx-orin-nano-8gb += " \
	/boot/tegra234-p3768-0000+p3767-0003-nv.dtb \
	/boot/tegra234-p3768-0000+p3767-0003-nv-super.dtb \
	/boot/tegra234-p3768-0000+p3767-0005-nv.dtb \
	/boot/tegra234-p3768-0000+p3767-0005-nv-super-ths1-no-dma.dtb \
"

FILES:${PN}:forecr-dsb-ornx-orin-nx-16gb += " \
	/boot \
	/boot/tegra234-p3767-camera-dsboard-ornx-imx477.dtbo \
	/boot/tegra234-p3767-camera-dsboard-ornx-imx219.dtbo \
	/boot/tegra234-p3768-0000+p3767-0000-nv-super.dtb \
"

FILES:${PN}:jetson-orin-nano-seeed-j3010 += " \
	/boot/tegra234-p3768-0000+p3767-0004-nv-super.dtb \
	/boot/tegra234-p3768-0000+p3767-0004-nv.dtb \
	/boot/devicetree/tegra234-p3767-camera-p3768-imx219-dual-seeed.dtbo \
"

FILES:${PN}:jetson-orin-nx-seeed-j4012 += " \
	/boot/tegra234-p3768-0000+p3767-0000-nv-super.dtb \
        /boot/tegra234-p3768-0000+p3767-0000-nv.dtb \
        /boot/devicetree/tegra234-p3767-camera-p3768-imx219-dual-seeed.dtbo \
"

addtask do_deploy before do_package after do_install
do_deploy[nostamp] = "1"
