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

signals:
    void gpsUpdated(QString utc, QString lat, QString lon);
};

#endif // GPS_THREAD_H
