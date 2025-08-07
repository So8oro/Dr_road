#include "calendar.h"
#include <QFile>
#include <QDir>
#include <QTextCharFormat>
#include <QPushButton>

CalendarDialog::CalendarDialog(QWidget *parent) : QDialog(parent) {
    setWindowTitle("날짜 선택");
    calendar = new QCalendarWidget(this);
    calendar->setSelectedDate(QDate::currentDate());
    buttonBox = new QDialogButtonBox(QDialogButtonBox::Ok | QDialogButtonBox::Cancel, this);
    
    QVBoxLayout *layout = new QVBoxLayout(this);
    layout->addWidget(calendar);
    layout->addWidget(buttonBox);
    
    connect(buttonBox, &QDialogButtonBox::accepted, this, &QDialog::accept);
    connect(buttonBox, &QDialogButtonBox::rejected, this, &QDialog::reject);
    
    /** 달이 변경될 때마다 스타일을 다시 적용 */
    connect(calendar, &QCalendarWidget::currentPageChanged, 
            this, &CalendarDialog::onCurrentPageChanged);
    
    /** 캘린더와 버튼의 폰트 크기를 25px로 설정 */
    calendar->setStyleSheet("font-size: 25px;");
    buttonBox->setStyleSheet("QPushButton { font-size: 25px; height: 50px; }");
    
    /** 로그가 있는 날짜들을 미리 찾아놓음 */
    existingLogDates = findExistingLogDates();
    
    /** 현재 날짜로 초기 설정 */
    QDate today = QDate::currentDate();
    calendar->setSelectedDate(today);
    calendar->showToday();
    
    /** 달력의 날짜 스타일을 적용 */
    applyDateStyles();
    
    /** 선택된 날짜가 변경될 때 OK 버튼 상태 업데이트 */
    connect(calendar, &QCalendarWidget::selectionChanged, 
            this, [this]() {
        QDate selected = calendar->selectedDate();
        bool isSelectable = isDateSelectable(selected);
        buttonBox->button(QDialogButtonBox::Ok)->setEnabled(isSelectable);
    });
    
    /** 초기 OK 버튼 상태 설정 (오늘 날짜 기준) */
    bool isTodaySelectable = isDateSelectable(today);
    buttonBox->button(QDialogButtonBox::Ok)->setEnabled(isTodaySelectable);
}

QDate CalendarDialog::selectedDate() const {
    return calendar->selectedDate();
}

/** 로그 파일이 있는 날짜를 찾는 함수 */
QList<QDate> CalendarDialog::findExistingLogDates() {
    QList<QDate> existingDates;
    QDir logDir("/home/ssafy/result/log");
    
    if (!logDir.exists()) {
        return existingDates;
    }
    
    QStringList files = logDir.entryList(QStringList() << "system_log_*.txt", QDir::Files);
    
    for (const QString& fileName : files) {
        if (fileName.length() >= 20) { /** system_log_YYYYMMDD.txt = 20자 */
            QString dateString = fileName.mid(11, 8); /** system_log_ 다음 8자리 */
            QDate date = QDate::fromString(dateString, "yyyyMMdd");
            if (date.isValid()) {
                existingDates.append(date);
            }
        }
    }
    
    return existingDates;
}

/** 특정 날짜가 선택 가능한지 확인하는 함수 */
bool CalendarDialog::isDateSelectable(const QDate& date) {
    return existingLogDates.contains(date);
}

/** 달이 변경되었을 때 호출되는 슬롯 */
void CalendarDialog::onCurrentPageChanged(int year, int month) {
    /** 현재 표시되는 달을 기준으로 스타일 적용 */
    applyDateStylesForMonth(year, month);
}

/** 현재 선택된 날짜의 달 기준으로 스타일을 적용하는 함수 */
void CalendarDialog::applyDateStyles() {
    QDate currentDate = calendar->selectedDate();
    applyDateStylesForMonth(currentDate.year(), currentDate.month());
}

/** 특정 년월에 대해 날짜 스타일을 적용하는 함수 */
void CalendarDialog::applyDateStylesForMonth(int year, int month) {
    /** 기본 포맷 (반투명, 선택 불가) */
    QTextCharFormat disabledFormat;
    disabledFormat.setForeground(QColor(180, 180, 180)); /** 연한 회색 */
    
    /** 활성화된 포맷 (선명, 선택 가능) */
    QTextCharFormat enabledFormat;
    enabledFormat.setForeground(QColor(0, 0, 0)); /** 검은색 */
    enabledFormat.setFontWeight(QFont::Bold);
    
    /** 지정된 년월의 모든 날짜에 대해 스타일 적용 */
    QDate firstDayOfMonth(year, month, 1);
    
    for (int day = 1; day <= firstDayOfMonth.daysInMonth(); ++day) {
        QDate date(year, month, day);
        
        if (existingLogDates.contains(date)) {
            calendar->setDateTextFormat(date, enabledFormat);
        } else {
            calendar->setDateTextFormat(date, disabledFormat);
        }
    }
}