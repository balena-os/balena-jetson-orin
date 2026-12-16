DESCRIPTION = "Generate UEFI capsule"

require recipes-bsp/tegra-binaries/tegra-binaries-${PV}.inc

inherit deploy l4t_bsp

JETSON_BOARD_SPEC:jetson-orin-nano-devkit-nvme = "jetson_board_spec_nano.cfg"
JETSON_BOARD_SPEC:jetson-orin-nx-xavier-nx-devkit = "jetson_board_spec_nx.cfg"
JETSON_BOARD_SPEC:jetson-agx-orin-devkit = "jetson_board_spec_agx_32gb.cfg"
JETSON_BOARD_SPEC:jetson-agx-orin-devkit-64gb = "jetson_board_spec_agx_64gb.cfg"
JETSON_BOARD_SPEC:jetson-orin-nano-seeed-j3010 = "jetson_board_spec_j3010_j4012.cfg"
JETSON_BOARD_SPEC:jetson-orin-nx-seeed-j4012 = "jetson_board_spec_j3010_j4012.cfg"
JETSON_BOARD_SPEC:forecr-dsb-ornx-orin-nano-8gb = "jetson_board_spec_forecr.cfg"
JETSON_BOARD_SPEC:forecr-dsb-ornx-orin-nx-16gb = "jetson_board_spec_forecr_orin_nx_16gb.cfg"
SRC_URI = " \
    file://Dockerfile \
    file://build.sh \
    file://${JETSON_BOARD_SPEC} \
    ${L4T_URI_BASE}/${L4T_BSP_PREFIX}_Linux_R${L4T_VERSION}_aarch64.tbz2;name=l4tbsp;unpack=0 \
    ${L4T_URI_BASE}/../sources/public_sources.tbz2;name=l4tsources;unpack=0 \
    https://developer.nvidia.com/downloads/embedded/L4T/r38_Release_v2.0/release/x-tools.tbz2;name=l4txtools;unpack=0 \
    https://developer.nvidia.com/downloads/embedded/l4t/overlay/overlay_pcie.tbz2;name=overlay_pcie;unpack=0; \
    https://forums.developer.nvidia.com/secure-uploads/nvidia/original/4X/3/f/5/3f5d061ec3bb5e99cd826ef87767c4e84465a516.tbz2;name=jp7_2_pcn211461_emmc_overlay;unpack=0; \
"

SRC_URI[l4tbsp.sha256sum] = "1626626cd827de0e350b8802033b9da653c69b2290accedb9e5d01f49607e099"
SRC_URI[l4tsources.sha256sum] = "87d2e31ff55beaf2373e2f288538585995b231fd5745ec21f39a668e36efab2f"
SRC_URI[l4txtools.sha256sum] = "6bf10ad05bc6a5f296e592a78d87771b87f0dc917337ba9f4ab4b0f7aabad889"
SRC_URI[overlay_pcie.sha256sum] = "308ea3df5fec6fbc3966e74b3dde7a6eab5f3acc7cc3c6e1ef7bf702e8f2114b"
SRC_URI[jp7_2_pcn211461_emmc_overlay.sha256sum] = "3cebb3e285f07411aae8c93989803b66265c0da988e2cc8b4d4d2df42e71436c"

PN = "uefi-capsule-container"

UEFI_CAPSULE:jetson-orin-nx-xavier-nx-devkit = "TEGRA_BL_Orin_NX.Cap.gz"
UEFI_CAPSULE:jetson-orin-nano-devkit-nvme = "TEGRA_BL_Orin_Nano.Cap.gz"
UEFI_CAPSULE:jetson-orin-nx-seeed-j4012 = "TEGRA_BL_Seeed_j4012.Cap.gz"
UEFI_CAPSULE:jetson-orin-nano-seeed-j3010 = "TEGRA_BL_Seeed_j3010.Cap.gz"
UEFI_CAPSULE:jetson-agx-orin-devkit="TEGRA_BL_3701.Cap.gz"
UEFI_CAPSULE:jetson-agx-orin-devkit-64gb = "TEGRA_BL_3701_64.Cap.gz"
UEFI_CAPSULE:forecr-dsb-ornx-orin-nano-8gb = "TEGRA_BL_Forecr_ORNX_LAN_Nano_8gb.Cap.gz"
UEFI_CAPSULE:forecr-dsb-ornx-orin-nx-16gb = "TEGRA_BL_Forecr_ORNX_Orin_NX_16gb.Cap.gz"

# Upstream uefi capsule recipe
# cannot be built due to python/rust dependencies
# and a rust update for all Yocto versions
# cannot be done at this point. We thus build
# the UEFI capsule in a container using this recipe.
PROVIDES = "uefi-capsule-container"

copy_seed_dtbs() {
    mkdir -p ${B}/custom_dtbs
    cp -r ${DEPLOY_DIR_IMAGE}/tegra234-j401-p3768-0000+p3767-000*-recomputer*.dtb ${B}/custom_dtbs
    cp ${DEPLOY_DIR_IMAGE}/tegra234-p3767-camera-p3768-imx219-dual-seeed.dtbo ${B}/custom_dtbs
}

do_compile:prepend:jetson-orin-nano-seeed-j3010(){
    copy_seed_dtbs
}

do_compile:prepend:jetson-orin-nx-seeed-j4012(){
    copy_seed_dtbs
}

do_compile () {
    # Not all boards have custom dtbs
    # referenced in their BSP machine conf files
    mkdir -p ${B}/custom_dtbs
    tar -cvzf ${B}/custom_dtbs.tar.gz -C ${B} custom_dtbs/
    mkdir -p ${B}/out
    cp ${UNPACKDIR}/Dockerfile ${B}/
    cp ${UNPACKDIR}/build.sh ${B}/

    cp ${DEPLOY_DIR_IMAGE}/uefi_t23x_general.bin ${B}/
    cp ${DEPLOY_DIR_IMAGE}/standalone_mm_optee.bin ${B}/
    chmod +x ${B}/build.sh
    cp ${UNPACKDIR}/${JETSON_BOARD_SPEC} ${B}/jetson_board_spec.cfg
    cp ${UNPACKDIR}/Jetson_Linux_R39.2.0_aarch64.tbz2 ${B}/
    cp ${UNPACKDIR}/public_sources.tbz2 ${B}/
    cp ${UNPACKDIR}/x-tools.tbz2 ${B}/
    cp ${UNPACKDIR}/overlay_pcie.tbz2 ${B}/
    cp ${UNPACKDIR}/3f5d061ec3bb5e99cd826ef87767c4e84465a516.tbz2 ${B}/
    IMAGETAG="${PN}:$(date +%s)-${MACHINE}"

    DOCKER_API_VERSION=1.24 docker build --tag ${IMAGETAG} ${B}/ --build-arg "DEVICE_TYPE=${MACHINE}"
    rm -f ${B}/out/qspi_flash_package.tar.gz
    DOCKER_API_VERSION=1.24 docker run --rm -v ${B}/out:/out -v "${HOME}":"${HOME}" -e EDK2_DOCKER_USER_HOME="${HOME}" -e DEVICE_TYPE="${MACHINE}" -e QSPI_FLASH_PACKAGE_SPEC="${QSPI_FLASH_PACKAGE_SPEC}" ${IMAGETAG} su /bin/bash -c "/build_dir/build.sh && cp /build_dir/Linux_for_Tegra/TEGRA_BL.Cap.gz /out/${UEFI_CAPSULE} && cp /build_dir/Linux_for_Tegra/jetson_board_spec.cfg /out/ && cp /build_dir/Linux_for_Tegra/bootloader/tos-optee_t234.img /out && cp ./build_dir/Linux_for_Tegra/kernel/dtb/L4TConfiguration.dtbo /out/ && { [ ! -f /build_dir/qspi_flash_package.tar.gz ] || cp /build_dir/qspi_flash_package.tar.gz /out/; }"
    DOCKER_API_VERSION=1.24 docker rmi -f ${IMAGETAG}
}

do_compile[network] = "1"

do_install() {
    install -d ${D}/opt/tegra-binaries/
    install -m 0644 ${B}/out/${UEFI_CAPSULE} ${D}/opt/tegra-binaries/${UEFI_CAPSULE}
    if [ -n "${QSPI_FLASH_PACKAGE_SPEC}" ]; then
        if [ ! -f ${B}/out/qspi_flash_package.tar.gz ]; then
            bbfatal "QSPI_FLASH_PACKAGE_SPEC is set but no QSPI flash package was generated"
        fi
        install -m 0644 ${B}/out/qspi_flash_package.tar.gz ${D}/opt/tegra-binaries/qspi_flash_package.tar.gz
    fi
}

do_deploy () {
    mkdir -p ${DEPLOY_DIR_IMAGE}/bootfiles/
    # For the flasher boot partition
    if [ -n "${QSPI_FLASH_PACKAGE_SPEC}" ]; then
        install -d ${DEPLOYDIR}/bootfiles
        install -m 0644 ${B}/out/qspi_flash_package.tar.gz ${DEPLOYDIR}/bootfiles/
    fi
}

# QSPI_FLASH_PACKAGE_SPEC (conf/machine) selects the board spec entry the QSPI
# flash package used by the flasher is built for. Boards without it keep
# flashing the prebuilt boot0 image from tegra-flash-dry.
QSPI_FLASH_PACKAGE_SPEC ??= ""

# The QSPI flash package is only needed by the flasher, which takes it from
# its boot partition, keep it out of the main package
PACKAGES =+ "${PN}-qspi-flash-package"
FILES:${PN}-qspi-flash-package = " /opt/tegra-binaries/qspi_flash_package.tar.gz "
ALLOW_EMPTY:${PN}-qspi-flash-package = "1"

FILES:${PN} = " /opt/tegra-binaries/ "

do_compile[nostamp] = "1"
do_deploy[nostamp] = "1"
do_compile[depends] += " edk2-firmware-tegra:do_deploy edk2-nvidia-standalone-mm:do_deploy jetson-dtbs:do_deploy"
do_convert_crlf_to_lf[depends] += " tegra-binaries:do_patch "
addtask do_deploy before do_package after do_install

# Redefine the global reproducible-build function as a no-op
# for this recipe to prevent shared-work directory race conditions.
python create_source_date_epoch_stamp() {
    pass
}

# Fixes QA Issue: File ... TEGRA_BL.Cap contains reference to TMPDIR
INSANE_SKIP:${PN} += "buildpaths"
