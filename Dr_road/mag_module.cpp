// mag_module.cpp
#include "mag_module.h"
#include "i2c_helper.h"
#include <unistd.h>
#include <QDebug>

#define MPU9250_ADDR 0x68
#define AK8963_ADDR  0x0C

// MPU9250 Registers
#define PWR_MGMT_1   0x6B
#define INT_PIN_CFG  0x37
#define ACCEL_XOUT_H 0x3B

// Magnetometer Registers
#define AK8963_CNTL1 0x0A
#define AK8963_HXL   0x03


bool mag_init() {
    qDebug() << "mag_init() ½ÃÀÛ";
    if (!i2c_write_byte(MPU9250_ADDR, PWR_MGMT_1, 0x00)) {
        qDebug() << "MPU9250 ÃÊ±âÈ­ ½ÇÆÐ (PWR_MGMT_1)";
        return false;
    }
    usleep(10000);

    if (!i2c_write_byte(MPU9250_ADDR, INT_PIN_CFG, 0x02)) {
        qDebug() << "MPU9250 bypass ¼³Á¤ ½ÇÆÐ (INT_PIN_CFG)";
        return false;
    }
    usleep(10000);

    // 3. AK8963 Power-down ¸ðµå ÁøÀÔ
    if (!i2c_write_byte(AK8963_ADDR, AK8963_CNTL1, 0x00)) {
        qDebug() << "AK8963 ÆÄ¿ö´Ù¿î ½ÇÆÐ";
        return false;
    }
    usleep(10000);

    // 4. AK8963 Continuous Measurement Mode 2 (0x16) ÁøÀÔ
    if (!i2c_write_byte(AK8963_ADDR, AK8963_CNTL1, 0x16)) {
        qDebug() << "AK8963 ÃøÁ¤¸ðµå ¼³Á¤ ½ÇÆÐ (CNTL1)";
        return false;
    }
    qDebug() << "mag_init() ¼º°ø";
    return true;
}
//bool mag_init() {
//    if (!i2c_write_byte(MPU9250_ADDR, PWR_MGMT_1, 0x00)) return false;
//    usleep(10000);
//    if (!i2c_write_byte(MPU9250_ADDR, INT_PIN_CFG, 0x02)) return false; // bypass enable
//    usleep(10000);
//    if (!i2c_write_byte(AK8963_ADDR, AK8963_CNTL1, 0x00)) return false; // power down
//    usleep(10000);
//    if (!i2c_write_byte(AK8963_ADDR, AK8963_CNTL1, 0x16)) return false; // continuous mode 2, 16-bit
//    usleep(10000);
//    return true;
//}

bool mag_read(int16_t &mx, int16_t &my, int16_t &mz) {
    uint8_t buf[6];
    if (!i2c_read_bytes(AK8963_ADDR, AK8963_HXL, buf, 6)){
        qDebug() << "mag read false";
        return false;
    }
    mx = (int16_t)((buf[1] << 8) | buf[0]);
    my = (int16_t)((buf[3] << 8) | buf[2]);
    mz = (int16_t)((buf[5] << 8) | buf[4]);
    return true;
}

bool accel_read(int16_t &ax, int16_t &ay, int16_t &az) {
    uint8_t buf[6];
    if (!i2c_read_bytes(MPU9250_ADDR, ACCEL_XOUT_H, buf, 6)) return false;
    ax = (int16_t)((buf[0] << 8) | buf[1]);
    ay = (int16_t)((buf[2] << 8) | buf[3]);
    az = (int16_t)((buf[4] << 8) | buf[5]);
    return true;
}
