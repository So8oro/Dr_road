#include "magnetometer_handler.h"
#include "mag_module.h"
#include "i2c_helper.h"
#include <cmath>
#include <QDebug>

// Ä®¸¸ ÇÊÅÍ º¯¼ö
float kalmanAngle = 0.0f;
float kalmanP = 1.0f;
const float Q_angle = 0.01f;  // ÇÁ·Î¼¼½º ³ëÀÌÁî
const float R_measure = 2.0f; // ÃøÁ¤ ³ëÀÌÁî

// ÁøºÏ ¡æ ÀÚºÏ º¯È¯À» À§ÇÑ ÀÚ±â ÆíÂ÷ (¼­¿ï ±âÁØ ¾à +7µµ)
const float MAGNETIC_DECLINATION = 7.0f;

float applyKalmanFilter(float newAngle) {
    kalmanP += Q_angle;
    float K = kalmanP / (kalmanP + R_measure);
    kalmanAngle += K * (newAngle - kalmanAngle);
    kalmanP *= (1 - K);
    return kalmanAngle;
}

MagThread::MagThread(QObject *parent)
    : QThread(parent) {}

bool MagThread::initMag() {
    qDebug() << "I2C init start(/dev/i2c-7)";

    if (!i2c_init("/dev/i2c-7")) {
        qDebug() << "i2c_init fail";
        emit magConnect(false);
        return false;
    }

    if (!mag_init()) {
        qDebug() << "mag_init fail";
        emit magConnect(false);
        return false;
    }

    emit magConnect(true);
    return true;
}

void MagThread::run() {
    if (!initMag()) {
        return;
    }

    while (true) {
        int16_t mx_raw, my_raw, mz_raw;
        int16_t ax_raw, ay_raw, az_raw;
        int offset_x = -140;
        int offset_y = 125;
        if (mag_read(mx_raw, my_raw, mz_raw) && accel_read(ax_raw, ay_raw, az_raw)) {

            float ax = (float)ax_raw;
            float ay = (float)ay_raw;
            float az = (float)az_raw;
            float mx = (float)mx_raw - offset_x;
            float my = (float)my_raw - offset_y;
            float mz = (float)mz_raw;

            //qDebug() << "Accel: ax =" << ax << ", ay =" << ay << ", az =" << az;
            //qDebug() << "Mag  : mx =" << mx << ", my =" << my << ", mz =" << mz;

            //qDebug() << QString::number(mx, 'f', 2).toFloat() <<","<< QString::number(my, 'f', 2).toFloat();

            float roll  = atan2(ay, az);
            float pitch = atan2(-ax, sqrt(ay * ay + az * az));

            float mx_comp = mx * cos(pitch) + mz * sin(pitch);
            float my_comp = mx * sin(roll) * sin(pitch) + my * cos(roll) - mz * sin(roll) * cos(pitch);

            float heading = atan2(my_comp, mx_comp);
            float heading_deg = heading * 180.0f / M_PI;

            heading_deg = 360.0f - heading_deg;
            if (heading_deg >= 360.0f) heading_deg -= 360.0f;

            // ÁøºÏ ¡æ ÀÚºÏ º¸Á¤
            float magnetic_heading = heading_deg - MAGNETIC_DECLINATION;
            if (magnetic_heading < 0) magnetic_heading += 360.0f;

            float filtered_heading = applyKalmanFilter(magnetic_heading);

            qDebug() << "Heading (True North): " << heading_deg;
            qDebug() << "Heading (Magnetic North): " << magnetic_heading;
            qDebug() << "Filtered Heading (Magnetic): " << filtered_heading;

            emit sendAzimuth((int)filtered_heading);
        }

        msleep(100); // 10Hz
    }

    i2c_close();
}
