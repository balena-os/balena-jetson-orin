FILESEXTRAPATHS:append := "${THISDIR}/${PN}"

# tar and gzip unpack the QSPI flash package. With --qspi-only,
# l4t_flash_from_kernel.sh needs bash, busybox applets and flash_erase and
# mtd_debug from mtd-utils.
RDEPENDS:${PN} += "bash tar gzip mtd-utils"
