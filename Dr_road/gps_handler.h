
#pragma once

#include <QObject>
#include <QSerialPort>
#include <QTimer>

class GPSHandler : public QObject {
    Q_OBJECT
public:
    explicit GPSHandler(QObject *parent = nullptr); //generator
    ~GPSHandler();

    void start(const QString &portName);    //open serial port
    void stop();    //close serialport

signals:
    void newGPSData(QString latitude, QString longitude);   //extract lat,long
    //if connect to GUI, can show QLabel, QTextEdit

private slots:
    void readSerial(); //if receive, called.

private:
    QSerialPort *serial;    //serialport instance
    QByteArray buffer;      //received raw data buffer

    void parseGPSLine(const QString &line);     //string parsing, such as $GNRMC,$GPRMC
    void resetBuffer(char *buf, int len);
    QString extractField(const QStringList &tokens, int index);
};
