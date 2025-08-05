#include "gps_handler.h"
#include "com.h"
#include "gps.h"  // ±âÁ¸ C Çì´õ ±×´ë·Î »ç¿ë
#include <QDebug>



double nmeaToDecimal(double nmeaValue, bool isLatitude) {
    int degrees = 0;
    double minutes = 0.0;

    if (isLatitude) {
        // ddmm.mmmm
        degrees = static_cast<int>(nmeaValue / 100);
        minutes = nmeaValue - (degrees * 100);
    } else {
        // dddmm.mmmm
        degrees = static_cast<int>(nmeaValue / 100);
        minutes = nmeaValue - (degrees * 100);
    }

    return degrees + (minutes / 60.0);
}
bool GpsThread::initGps(){
    int fd = open_port("/dev/ttyACM0");

    if(fd <0){
        emit gpsConnect(false);
        return false;
    }
    emit gpsConnect(true);
    return true;
}
double GpsThread::applyKalman(double& x, double& P, double z) {
    // ¿¹Ãø
    P += Q_gps;

    // ÀÌµæ °è»ê
    double K = P / (P + R_gps);

    // ¾÷µ¥ÀÌÆ®
    x += K * (z - x);
    P *= (1 - K);

    return x;
}
void GpsThread::run()
{
//    int fd = open_port("/dev/ttyACM0");
//    if (set_com_config(fd, 115200, 8, 'N', 1) < 0) {
//        qDebug() << "gps init failed";
//        emit gpsConnect(false);
//        return;
//    }

    int fd = open_port("/dev/ttyTHS1"); // Æ÷Æ® º¯°æ
        if (set_com_config(fd, 9600, 8, 'N', 1) < 0) { // Baud rate 9600À¸·Î º¯°æ
            qDebug() << "gps init failed";
            emit gpsConnect(false);
            return;

        }
    emit gpsConnect(true);

    char buffer[BUFFER_SIZE];
    while (true)
    {
        memset(buffer, 0, BUFFER_SIZE);
        int size = read_Buffer(fd, buffer);
        if (size > 0)
        {
            read_GPS_Data(buffer);
            parse_GpsDATA();

            qDebug() << Save_Data.GPS_DATA;
            if (Save_Data.ParseData_Flag == 1 && Save_Data.Usefull_Flag == 1)
            {
                QString str_lat = QString::fromLatin1(Save_Data.Slatitude);
                QString str_lon = QString::fromLatin1(Save_Data.Slongitude);
                double rawLat = str_lat.toDouble();
                double rawLon = str_lon.toDouble();

                // Ä®¸¸ ÇÊÅÍ Àû¿ë
                double filteredLat = applyKalman(kalmanLat, kalmanLatP, rawLat);
                double filteredLon = applyKalman(kalmanLon, kalmanLonP, rawLon);



                gps_data.latitude = nmeaToDecimal(filteredLat, true);
                gps_data.longitude = nmeaToDecimal(filteredLon, false);
                QString latStr = QString::number(gps_data.latitude, 'f', 8);
                QString lonStr = QString::number(gps_data.longitude, 'f', 8);
                qDebug() << "[GPS Raw] lat:" << latStr << ", lon:" << lonStr;
                emit gpsUpdated(gps_data.latitude, gps_data.longitude);

                Save_Data.ParseData_Flag = 0;
                Save_Data.Usefull_Flag = 0;
            }
        }
        msleep(500);
    }
}

GpsThread::GpsThread(QObject *parent)
    : QThread(parent)
{
}
