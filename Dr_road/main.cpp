#include "mainwindow.h"
#include "python_bridge.h"
#include <QApplication>
#include <QDebug>

int main(int argc, char *argv[])
{
    QApplication app(argc, argv);
    if (!PyBootstrapOnce()) {
           qCritical() << "Python bootstrap failed";
           return 1;
       }
    MainWindow window;

    //window.resize(720, 480);  // 원하는 크기로
    //window.show();             // 일반 창으로 띄움
                   //
    // 배포용
    window.setWindowFlags(Qt::FramelessWindowHint);
    window.showFullScreen();
    int rc = app.exec();

        // ¡Ú ¸ðµç QThread°¡ Á¾·áµÈ µÚ(¿¹: ¼Ò¸êÀÚ¿¡¼­ wait()) ¸¶Áö¸·¿¡ 1È¸ Á¾·á
        PyShutdownOnce();
        return rc;
}
