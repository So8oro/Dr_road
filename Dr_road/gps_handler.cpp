#include "gps_handler.h"
#include "com.h"
#include "gps.h"  // ±âÁ¸ C Çì´õ ±×´ë·Î »ç¿ë

void GpsThread::run()
{
    int fd = open_port("/dev/ttyACM0");
    if (set_com_config(fd, 115200, 8, 'N', 1) < 0) return;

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
                emit gpsUpdated(
                    QString::fromLatin1(Save_Data.UTCTime),
                    QString::fromLatin1(Save_Data.Slatitude),
                    QString::fromLatin1(Save_Data.Slongitude)
                );
                Save_Data.ParseData_Flag = 0;
                Save_Data.Usefull_Flag = 0;
            }
        }

        msleep(500); // 0.5ÃÊ ÁÖ±â
    }
}
