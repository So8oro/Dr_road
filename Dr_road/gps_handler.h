#ifndef GPS_THREAD_H
#define GPS_THREAD_H

#include <QThread>
#include <QString>


struct{
    double latitude;
    double longitude;
}gps_data;

// ±âÁ¸ gps.h ±¸Á¶Ã¼¸¦ Á÷Á¢ ¾²°Å³ª ¿©±â¼­ ÀçÁ¤ÀÇ °¡´É
class GpsThread : public QThread
{
    Q_OBJECT

public:
    void run() override;
    explicit GpsThread(QObject *parent = nullptr);
    bool initGps();  // ÃÊ±â ¿¬°á È®ÀÎ ÇÔ¼ö

signals:
    void gpsUpdated(double latitude, double longitude);
    void gpsConnect(bool connected);  // ¿¬°á »óÅÂ ¾Ë¸²¿ë ½Ã±×³Î
};

#endif // GPS_THREAD_H
