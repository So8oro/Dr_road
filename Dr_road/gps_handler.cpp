#include "gps_handler.h"
#include "com.h"
#include "gps.h"  // ±âÁ¸ C Çì´õ ±×´ë·Î »ç¿ë
#include <QDebug>

bool GpsThread::initGps(){
    int fd = open_port("/dev/ttyACM0");

    if(fd <0){
        emit gpsConnect(false);
        return false;
    }
    emit gpsConnect(true);
    return true;
}

void GpsThread::run()
{

    int fd = open_port("/dev/ttyACM0");
       if (set_com_config(fd, 115200, 8, 'N', 1) < 0) {
           qDebug()<<"gps init failed";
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
            if (Save_Data.ParseData_Flag == 1 && Save_Data.Usefull_Flag == 1)
            {

                QString str_lat = QString::fromLatin1(Save_Data.Slatitude);
                QString str_lon = QString::fromLatin1(Save_Data.Slongitude);
                qDebug()<<"lat : "<<str_lat <<", lon :"<< str_lon;
                gps_data.latitude = str_lat.toDouble();
                gps_data.longitude = str_lon.toDouble();
                emit gpsUpdated(gps_data.latitude,gps_data.longitude);

                Save_Data.ParseData_Flag = 0;
                Save_Data.Usefull_Flag = 0;
            }
        }

        msleep(500); // 0.5ÃÊ ÁÖ±â
    }
}

GpsThread::GpsThread(QObject *parent)
    : QThread(parent)
{
}
