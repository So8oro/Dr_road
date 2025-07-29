#ifndef GPS_THREAD_H
#define GPS_THREAD_H

#include <QThread>
#include <QString>

// ±âÁ¸ gps.h ±¸Á¶Ã¼¸¦ Á÷Á¢ ¾²°Å³ª ¿©±â¼­ ÀçÁ¤ÀÇ °¡´É
class GpsThread : public QThread
{
    Q_OBJECT
public:
    void run() override;
    bool initGps();  // ÃÊ±â ¿¬°á È®ÀÎ ÇÔ¼ö

signals:
    void gpsUpdated(QString utc, QString lat, QString lon);
    void gpsConnect(bool connected);  // ¿¬°á »óÅÂ ¾Ë¸²¿ë ½Ã±×³Î
};

#endif // GPS_THREAD_H
