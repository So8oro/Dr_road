// mag_module.cpp
#include "mag_module.h"
#include "i2c_helper.h"
#include <unistd.h>
#include <QDebug>

#define MPU9250_ADDR 0x68
#define AK8963_ADDR  0x0C

/** MPU9250 Registers */
#define PWR_MGMT_1   0x6B
#define INT_PIN_CFG  0x37
#define ACCEL_XOUT_H 0x3B

/** AK8963 Magnetometer Registers */
#define AK8963_WIA   0x00  /** Device ID register */
#define AK8963_ST1   0x02  /** Status 1 register */
#define AK8963_HXL   0x03  /** Measurement data registers */
#define AK8963_ST2   0x09  /** Status 2 register */
#define AK8963_CNTL1 0x0A  /** Control 1 register */
#define AK8963_CNTL2 0x0B  /** Control 2 register */

bool mag_init() {
    qDebug() << "mag_init() ½ÃÀÛ";

    /** MPU9250 ÃÊ±âÈ­ */
    if (!i2c_write_byte(MPU9250_ADDR, PWR_MGMT_1, 0x00)) {
        qDebug() << "MPU9250 ÃÊ±âÈ­ ½ÇÆÐ (PWR_MGMT_1)";
        return false;
    }
    usleep(10000);

    /** I2C bypass ¸ðµå È°¼ºÈ­ */
    if (!i2c_write_byte(MPU9250_ADDR, INT_PIN_CFG, 0x02)) {
        qDebug() << "MPU9250 bypass ¼³Á¤ ½ÇÆÐ (INT_PIN_CFG)";
        return false;
    }
    usleep(10000);

    /** AK8963 µð¹ÙÀÌ½º ID È®ÀÎ */
    uint8_t device_id;
    if (!i2c_read_bytes(AK8963_ADDR, AK8963_WIA, &device_id, 1)) {
        qDebug() << "AK8963 µð¹ÙÀÌ½º ID ÀÐ±â ½ÇÆÐ";
        return false;
    }

    if (device_id != 0x48) {
        qDebug() << "AK8963 µð¹ÙÀÌ½º ID ºÒÀÏÄ¡: " << device_id << " (¿¹»ó: 0x48)";
        return false;
    }

    /** AK8963 ¼ÒÇÁÆ® ¸®¼Â */
    if (!i2c_write_byte(AK8963_ADDR, AK8963_CNTL2, 0x01)) {
        qDebug() << "AK8963 ¼ÒÇÁÆ® ¸®¼Â ½ÇÆÐ";
        return false;
    }
    usleep(100000); /** ¸®¼Â ÈÄ ÃæºÐÇÑ ´ë±â ½Ã°£ */

    /** ÆÄ¿ö ´Ù¿î ¸ðµå·Î ¼³Á¤ */
    if (!i2c_write_byte(AK8963_ADDR, AK8963_CNTL1, 0x00)) {
        qDebug() << "AK8963 ÆÄ¿ö ´Ù¿î ¼³Á¤ ½ÇÆÐ";
        return false;
    }
    usleep(10000);

    /** ¿¬¼Ó ÃøÁ¤ ¸ðµå 2 (100Hz), 16-bit ¼³Á¤ */
    if (!i2c_write_byte(AK8963_ADDR, AK8963_CNTL1, 0x16)) {
        qDebug() << "AK8963 ¿¬¼Ó ÃøÁ¤ ¸ðµå ¼³Á¤ ½ÇÆÐ";
        return false;
    }
    usleep(10000);

    qDebug() << "mag_init() ¼º°ø";
    return true;
}

bool mag_read(int16_t &mx, int16_t &my, int16_t &mz) {
    /** »õ·Î¿î µ¥ÀÌÅÍ°¡ ÁØºñµÇ¾ú´ÂÁö È®ÀÎ */
    uint8_t st1;
    if (!i2c_read_bytes(AK8963_ADDR, AK8963_ST1, &st1, 1)) {
        qDebug() << "AK8963 ST1 ·¹Áö½ºÅÍ ÀÐ±â ½ÇÆÐ";
        return false;
    }

    /** µ¥ÀÌÅÍ ÁØºñ ¿Ï·á È®ÀÎ (DRDY bit) */
    if (!(st1 & 0x01)) {
        qDebug() << "AK8963 µ¥ÀÌÅÍ°¡ ÁØºñµÇÁö ¾ÊÀ½";
        return false;
    }

    /** ÀÚ±âÀå µ¥ÀÌÅÍ ÀÐ±â (6¹ÙÀÌÆ®) */
    uint8_t buf[6];
    if (!i2c_read_bytes(AK8963_ADDR, AK8963_HXL, buf, 6)) {
        qDebug() << "AK8963 ÀÚ±âÀå µ¥ÀÌÅÍ ÀÐ±â ½ÇÆÐ";
        return false;
    }

    /** »óÅÂ ·¹Áö½ºÅÍ 2 È®ÀÎ (¿À¹öÇÃ·Î¿ì Ã¼Å©) */
    uint8_t st2;
    if (!i2c_read_bytes(AK8963_ADDR, AK8963_ST2, &st2, 1)) {
        qDebug() << "AK8963 ST2 ·¹Áö½ºÅÍ ÀÐ±â ½ÇÆÐ";
        return false;
    }

    /** ¿À¹öÇÃ·Î¿ì È®ÀÎ */
    if (st2 & 0x08) {
        qDebug() << "AK8963 ÀÚ±âÀå ¼¾¼­ ¿À¹öÇÃ·Î¿ì ¹ß»ý";
        return false;
    }

    /** ¸®Æ² ¿£µð¾È Çü½ÄÀ¸·Î 16ºñÆ® °ª ±¸¼º */
    mx = (int16_t)((buf[1] << 8) | buf[0]);
    my = (int16_t)((buf[3] << 8) | buf[2]);
    mz = (int16_t)((buf[5] << 8) | buf[4]);

    return true;
}

bool accel_read(int16_t &ax, int16_t &ay, int16_t &az) {
    uint8_t buf[6];
    if (!i2c_read_bytes(MPU9250_ADDR, ACCEL_XOUT_H, buf, 6)) {
        return false;
    }

    /** ºò ¿£µð¾È Çü½ÄÀ¸·Î 16ºñÆ® °ª ±¸¼º */
    ax = (int16_t)((buf[0] << 8) | buf[1]);
    ay = (int16_t)((buf[2] << 8) | buf[3]);
    az = (int16_t)((buf[4] << 8) | buf[5]);
    return true;
}
