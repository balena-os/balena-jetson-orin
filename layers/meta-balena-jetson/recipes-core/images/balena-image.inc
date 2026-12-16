IMAGE_FSTYPES += "balenaos-img"

do_rootfs:balenaos-img[depends] += " tegra-flash-dry:do_install nvidia-kernel-oot:do_deploy "
DTBFILE ?= "${@os.path.basename(d.getVar('KERNEL_DEVICETREE', True).split()[0])}"

do_resin_boot_dirgen_and_deploy[depends] += "l4t-launcher-extlinux:do_install"

IMAGE_INSTALL:append:forecr-dsb-ornx-orin-nano-8gb = " can-utils "

# We don't mount or use the esp partition, so let's
# remove the systemd mounts that delay booting
IMAGE_INSTALL:remove = "setup-nv-boot-control-service"

MACHINE_EXTRA_RRECOMMENDS += " kernel-image-initramfs"
MACHINE_EXTRA_RDEPENDS += " kernel-image-initramfs"

IMAGE_INSTALL:remove = "kernel-image-image"

# Both the OS and the flasher image boot through the balena bootloader,
# which L4TLauncher loads from resin-boot or flash-boot respectively,
# together with the device-trees referenced by its extlinux.conf
BALENA_BOOT_PARTITION_FILES:append:jetson-orin-nano-devkit-nvme = " \
    balena-bootloader/${BALENA_BOOTLOADER_KERNEL_IMAGETYPE}-initramfs-${MACHINE}.bin:/boot/${BALENA_BOOTLOADER_KERNEL_IMAGETYPE} \
    balena-bootloader/extlinux.conf:/boot/extlinux/extlinux.conf \
"
BALENA_BOOT_PARTITION_FILES:append:jetson-orin-nano-seeed-j3010 = " \
    balena-bootloader/${BALENA_BOOTLOADER_KERNEL_IMAGETYPE}-initramfs-${MACHINE}.bin:/boot/${BALENA_BOOTLOADER_KERNEL_IMAGETYPE} \
    balena-bootloader/extlinux.conf:/boot/extlinux/extlinux.conf \
"

BALENA_BOOT_PARTITION_FILES:append:forecr-dsb-ornx-orin-nx-16gb = " \
    balena-bootloader/${BALENA_BOOTLOADER_KERNEL_IMAGETYPE}-initramfs-${MACHINE}.bin:/boot/${BALENA_BOOTLOADER_KERNEL_IMAGETYPE} \
    balena-bootloader/extlinux.conf:/boot/extlinux/extlinux.conf \
"


BALENA_BOOTLOADER_DEPLOY = ""
BALENA_BOOTLOADER_DEPLOY:jetson-orin-nano-devkit-nvme = "virtual/balena-bootloader:do_deploy"
BALENA_BOOTLOADER_DEPLOY:jetson-orin-nano-seeed-j3010 = "virtual/balena-bootloader:do_deploy"
BALENA_BOOTLOADER_DEPLOY:forecr-dsb-ornx-orin-nx-16gb = "virtual/balena-bootloader:do_deploy"

do_rootfs[depends] += "${BALENA_BOOTLOADER_DEPLOY}"
do_image_balenaos_img[depends] += "${BALENA_BOOTLOADER_DEPLOY}"

python balena_bootloader_dtbs_handler () {
    import glob
    rootfs = d.getVar('IMAGE_ROOTFS')
    for pattern in ['boot/*.dtb', 'boot/devicetree/*.dtbo']:
        for path in sorted(glob.glob(os.path.join(rootfs, pattern))):
            d.appendVar('BALENA_BOOT_PARTITION_FILES', ' %s:/%s' % (path, os.path.relpath(path, rootfs)))
}

BALENA_BOOTLOADER_PREFUNCS = ""
BALENA_BOOTLOADER_PREFUNCS:jetson-orin-nano-devkit-nvme = "balena_bootloader_dtbs_handler"
BALENA_BOOTLOADER_PREFUNCS:jetson-orin-nano-seeed-j3010 = "balena_bootloader_dtbs_handler"
BALENA_BOOTLOADER_PREFUNCS:forecr-dsb-ornx-orin-nx-16gb = "balena_bootloader_dtbs_handler"

do_resin_boot_dirgen_and_deploy[prefuncs] += "${BALENA_BOOTLOADER_PREFUNCS}"
