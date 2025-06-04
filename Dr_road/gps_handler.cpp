#include "gps_handler.h"
#include <QDebug>

GPSHandler::GPSHandler(QObject *parent) : QObject(parent) {
    serial = new QSerialPort(this); //dynamically generate the QSerialPort
    connect(serial, &QSerialPort::readyRead, this, &GPSHandler::readSerial);
    // connect Signal - slot, if receive data for serial port, automatically called

}

GPSHandler::~GPSHandler() { //~GPSHandler : Destructor
    stop();
    // if Destructed the object, opened serialport being safely closed
}

void GPSHandler::start(const QString &portName) {
    serial->setPortName(portName); //portname, such as "/dev/ttyUSB"
    serial->setBaudRate(QSerialPort::Baud115200);
    serial->setDataBits(QSerialPort::Data8);
    serial->setParity(QSerialPort::NoParity);
    serial->setStopBits(QSerialPort::OneStop);
    serial->setFlowControl(QSerialPort::NoFlowControl);
    if (!serial->open(QIODevice::ReadOnly)) {
        qWarning() << "Failed to open port:" << portName;
    }
}

void GPSHandler::stop() {
    if (serial->isOpen()) serial->close();
}

void GPSHandler::readSerial() {
    buffer += serial->readAll();    //save to buffer
    while (buffer.contains('\n')) { //process one line each time, find \n
        int idx = buffer.indexOf('\n');
        QByteArray line = buffer.left(idx).trimmed();
        buffer.remove(0, idx + 1);

        QString strLine = QString::fromUtf8(line);
        //parsing data : GPRMC(lat,long), GPGSV(Azimuth)
        if (strLine.startsWith("$GPRMC") || strLine.startsWith("$GPGSV")) {
            parseGPSLine(strLine);
        }
    }
}

void GPSHandler::parseGPSLine(const QString &line) {
    QStringList tokens = line.split(',');
    if (tokens.size() < 7) return;

    QString valid = tokens[2];
    if (valid != "A") return; // 'A' = valid data

    QString rawLat = tokens[3]; // e.g. "3723.2475" //lat
    QString ns = tokens[4];
    QString rawLon = tokens[5]; //long
    QString ew = tokens[6];

    QString latitude = rawLat + " " + ns;
    QString longitude = rawLon + " " + ew;

    emit newGPSData(latitude, longitude);
}
