include balena-image.inc

do_image:balenaos-img[depends] += " tegra-flash-dry:do_deploy l4t-launcher-extlinux:do_install "

# Leave some space, just in case future L4Ts add device specific partitions
# All values are in KiB
DEVICE_SPECIFIC_SPACE:jetson-agx-orin-devkit = "331776"
DEVICE_SPECIFIC_SPACE:jetson-orin-nx-xavier-nx-devkit = "331776"
DEVICE_SPECIFIC_SPACE:jetson-orin-nano-devkit-nvme = "598016"
DEVICE_SPECIFIC_SPACE:jetson-orin-nx-seeed-j4012 = "598016"
DEVICE_SPECIFIC_SPACE:jetson-orin-nano-seeed-j3010 = "598016"
DEVICE_SPECIFIC_SPACE:jetson-agx-orin-devkit-64gb = "598016"
DEVICE_SPECIFIC_SPACE:forecr-dsb-ornx-orin-nano-8gb = "598016"
DEVICE_SPECIFIC_SPACE:forecr-dsb-ornx-orin-nx-16gb = "598016"

BALENA_BOOT_SIZE:jetson-orin-nx-xavier-nx-devkit = "121440"
BALENA_BOOT_SIZE:jetson-orin-nano-devkit-nvme = "121440"
BALENA_BOOT_SIZE:jetson-orin-nano-seeed-j3010 = "121440"
BALENA_BOOT_SIZE:jetson-agx-orin-devkit-64gb = "97280"

IMAGE_ROOTFS_SIZE:jetson-agx-orin-devkit = "1003520"
IMAGE_ROOTFS_SIZE:jetson-orin-nx-xavier-nx-devkit = "983040"
IMAGE_ROOTFS_SIZE:jetson-orin-nx-seeed-j4012 = "733184"
IMAGE_ROOTFS_SIZE:jetson-orin-nano-devkit-nvme = "733184"
IMAGE_ROOTFS_SIZE:jetson-orin-nano-seeed-j3010 = "733184"
IMAGE_ROOTFS_SIZE:jetson-agx-orin-devkit-64gb = "827392"
IMAGE_ROOTFS_SIZE:forecr-dsb-ornx-orin-nano-8gb = "733184"

# Use larger boot and root partitions
# for the EdgeAI Orin NX16GB  and Forecr DSBOARD ORNX
# starting with the first release
BALENA_BOOT_SIZE:edgeai-orn-nx:forcevariable = "194560"
IMAGE_ROOTFS_SIZE:edgeai-orn-nx:forcevariable = "1474560"

BALENA_BOOT_SIZE:forecr-dsb-ornx-orin-nx-16gb ="194560"
IMAGE_ROOTFS_SIZE:forecr-dsb-ornx-orin-nx-16gb = "1474560"


BALENA_BOOT_PARTITION_FILES:append = " \
    bootfiles/EFI/BOOT/BOOTAA64.efi:/EFI/BOOT/BOOTAA64.efi \
    extra_uEnv.txt:/extra_uEnv.txt \
"

# The balena bootloader, its extlinux.conf and the device-trees are
# installed by balena-image.inc, the bootenv is only used by the OS image
BALENA_BOOT_PARTITION_FILES:append:jetson-orin-nano-devkit-nvme = " \
    balena-bootloader/bootenv:/bootenv \
"
BALENA_BOOT_PARTITION_FILES:append:jetson-orin-nano-seeed-j3010 = " \
    balena-bootloader/bootenv:/bootenv \
"

BALENA_BOOT_PARTITION_FILES:append:forecr-dsb-ornx-orin-nx-16gb = " \
    balena-bootloader/bootenv:/bootenv \
"

PART_SPEC_FILE = "partition_specification234.txt"
PART_SPEC_FILE:jetson-orin-nano-devkit-nvme = "partition_specification234_orin_nano.txt"
PART_SPEC_FILE:jetson-orin-nx-seeed-j4012 = "partition_specification234_orin_nano.txt"
PART_SPEC_FILE:jetson-orin-nano-seeed-j3010 = "partition_specification234_orin_nano.txt"
PART_SPEC_FILE:jetson-agx-orin-devkit-64gb = "partition_specification234_orin_nano.txt"
PART_SPEC_FILE:forecr-dsb-ornx-orin-nano-8gb = "partition_specification234_orin_nano.txt"
PART_SPEC_FILE:forecr-dsb-ornx-orin-nx-16gb = "partition_specification234_orin_nano.txt"

IMAGE_INSTALL:append = " \
    kernel-image-initramfs \
    tegra-redundant-boot \
    tegra-nv-boot-control-config \
    tegra-eeprom-tool \
    setup-nv-boot-control \
    uefi-capsule-container \
    tegra-nvfancontrol \
    tegra-nvpower \
    parted \
    gptfdisk \
    tegra-nvpmodel \
    tegra-configs-udev \
    mtd-utils \
    tegra-bluetooth \
    tegra-wifi \
    l4t-launcher-extlinux \
    jetson-qspi-manager \
    jetson-dtbs \
    tegra-firmware-tegra234 tegra-firmware-vic kernel-module-rtl8822ce tegra-firmware-rtl8822 \
    nvidia-kernel-oot-dtb nvidia-kernel-oot-dtbo nvidia-kernel-oot-display nvidia-kernel-oot-cameras nvidia-kernel-oot-bluetooth nvidia-kernel-oot-wifi \
    nvidia-kernel-oot-canbus nvidia-kernel-oot-virtualization nvidia-kernel-oot-base nvidia-drm-loadconf \
    kernel-module-r8126 kernel-module-r8168 linux-firmware-rtl8168 linux-noble-nvidia-tegra-extlinux nvidia-kernel-oot-compute-nvgpu \
"

IMAGE_INSTALL:append:forecr-dsb-ornx-orin-nano-8gb = " can-utils "
IMAGE_INSTALL:append:jetson-orin-nano-devkit-nvme = " grub-editenv "
IMAGE_INSTALL:append:jetson-orin-nano-seeed-j3010 = " grub-editenv "
IMAGE_INSTALL:append:forecr-dsb-ornx-orin-nx-16gb = " can-utils grub-editenv "

check_size() {
    file_path=${1}
    [ -f "${file_path}" ] || bbfatal "Specified path does not exist: ${file_path}"
    file_size=$(ls -l ${file_path} | awk '{print $5}')
    part_size=${2}

    if [ "$file_size" -ge "$part_size" ]; then
        bbfatal "File ${file_path} too big for raw partition!"
    fi;
}

device_specific_configuration() {
    partitions=$(cat "${DEPLOY_DIR_IMAGE}/tegra-binaries/${PART_SPEC_FILE}")
    echo "device_specific_configuration: Partitions list: ${partitions}"
    START=40
    for n in ${partitions}; do
        part_name=$(echo $n | cut -d ':' -f 1)
        file_name=$(echo $n | cut -d ':' -f 2)
        part_size=$(echo $n | cut -d ':' -f 3)
        END=$(expr ${START} \+ ${part_size} \- 1)
        echo "device_specific_configuration: file: ${file_name}, part: ${part_name}, start: ${START} - size: ${part_size} end: ${END}"
        parted -s ${BALENA_RAW_IMG} unit s mkpart $part_name ${START} ${END}
        if [ ! "$file_name" = "none.bin" ]; then
            file_path=$(find ${DEPLOY_DIR_IMAGE}/tegra-binaries -name $file_name)
            check_size ${file_path} $(expr ${part_size} \* 512)
            dd if=$file_path of=${BALENA_RAW_IMG} conv=notrunc seek=${START} bs=512
        else
            dd if=/dev/zero of=${BALENA_RAW_IMG} conv=notrunc seek=${START} bs=512 count=${part_size}
      fi
      START=$(expr ${END} \+ 1)
    done
}

BALENA_STATE_SIZE:jetson-agx-orin-devkit-64gb = "20480"
BALENA_BOOT_SIZE:jetson-agx-orin-devkit = "40960"
BALENA_STATE_SIZE:jetson-agx-orin-devkit = "20480"
BALENA_STATE_SIZE:jetson-orin-nano-devkit-nvme = "20480"
BALENA_STATE_SIZE:jetson-orin-nano-seeed-j3010 = "20480"
BALENA_STATE_SIZE:jetson-orin-nx-xavier-nx-devkit = "20480"
