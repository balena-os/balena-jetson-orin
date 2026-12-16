FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI:append = " \
    file://copy_jetson_artifacts.patch \
"

# We don't install the recovery module
# because these boards do have a debug uart port.
# However, we need to fix the missing libcre build failure:
RDEPENDS:initramfs-module-recovery:remove = "android-tools android-tools-adbd"

BOOT_ARTIFACT = "boot0.img.gz"
BOOT_ARTIFACT:forecr-dsb-ornx-orin-nx-16gb = "qspi_flash_package.tar.gz"

do_patch[postfuncs] += "fixup_placeholders"
fixup_placeholders() {
    if [ -n "${BOOT_ARTIFACT}" ]; then
        bbnote "Replacing @@BOOT_ARTIFACT@@ placeholder in source files with ${BOOT_ARTIFACT}"

        # Scan the source trees safely, explicitly avoiding massive environment sysroots
        find ${S}/..  -type f \( -name "*.h" \) \
            -not -path "*/recipe-sysroot*" -not -path "*/.git/*" \
            -exec sed -i "s/@@BOOT_ARTIFACT@@/${BOOT_ARTIFACT}/g" {} + 2>/dev/null || true
    fi

}
