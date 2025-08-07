#ifndef CALENDAR_H
#define CALENDAR_H
#include <QDialog>
#include <QCalendarWidget>
#include <QDialogButtonBox>
#include <QPushButton>
#include <QVBoxLayout>

class CalendarDialog : public QDialog {
    Q_OBJECT
public:
    explicit CalendarDialog(QWidget *parent = nullptr);
    QDate selectedDate() const;

private slots:
    /** 달이 변경되었을 때 호출되는 슬롯 */
    void onCurrentPageChanged(int year, int month);

private:
    /** 현재 선택된 날짜의 달 기준으로 스타일 적용 함수 */
    void applyDateStyles();
    
    /** 특정 년월에 대해 날짜 스타일을 적용하는 함수 */
    void applyDateStylesForMonth(int year, int month);
    
    /** 파일이 있는 날짜를 찾는 함수 */
    QList<QDate> findExistingLogDates();
    
    /** 특정 날짜가 선택 가능한지 확인하는 함수 */
    bool isDateSelectable(const QDate& date);

    QCalendarWidget *calendar;
    QDialogButtonBox *buttonBox;
    QList<QDate> existingLogDates; /** 로그가 있는 날짜들을 저장 */
};

#endif // CALENDAR_H