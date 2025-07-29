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

float applyKalmanFilter(float newAngle) {
    // ¿¹Ãø ´Ü°è
    kalmanP += Q_angle;

    // ¾÷µ¥ÀÌÆ® ´Ü°è
    float K = kalmanP / (kalmanP + R_measure);
    kalmanAngle += K * (newAngle - kalmanAngle);
    kalmanP *= (1 - K);

    return kalmanAngle;
}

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

        if (mag_read(mx_raw, my_raw, mz_raw) && accel_read(ax_raw, ay_raw, az_raw)) {
            // ¼¾¼­°ªÀ» float·Î º¯È¯ (¹üÀ§¿¡ ¸Â°Ô ½ºÄÉÀÏ¸µ °¡´É)
            float ax = (float)ax_raw;
            float ay = (float)ay_raw;
            float az = (float)az_raw;
            float mx = (float)mx_raw;
            float my = (float)my_raw;
            float mz = (float)mz_raw;
            qDebug() << "Accel: ax =" << ax << ", ay =" << ay << ", az =" << az;
            qDebug() << "Mag  : mx =" << mx << ", my =" << my << ", mz =" << mz;
            // Roll, Pitch °è»ê (rad)
            float roll  = atan2(ay, az);
            float pitch = atan2(-ax, sqrt(ay * ay + az * az));

            // Tilt º¸Á¤µÈ ÁöÀÚ±â°ª
            float mx_comp = mx * cos(pitch) + mz * sin(pitch);
            float my_comp = mx * sin(roll) * sin(pitch) + my * cos(roll) - mz * sin(roll) * cos(pitch);

            // ¹æÀ§°¢ °è»ê (rad ¡æ deg)
            float heading = atan2(-my_comp, mx_comp);
            float heading_deg = heading * 180.0f / M_PI;
            if (heading_deg < 0) heading_deg += 360.0f;

            // Ä®¸¸ ÇÊÅÍ Àû¿ë
            float filtered_heading = applyKalmanFilter(heading_deg);

            // µð¹ö±× ·Î±× (ÇÊ¿ä ½Ã)
            // qDebug() << "Heading: " << heading_deg << "Filtered: " << filtered_heading;

            emit sendAzimuth((int)filtered_heading);
            // ¿øÇÑ´Ù¸é heading_deg or filtered_headingµµ signal·Î º¸³¾ ¼ö ÀÖÀ½
        }

        msleep(100); // 10Hz
    }

    i2c_close();
}
MagThread::MagThread(QObject *parent)
    : QThread(parent)
{
}
