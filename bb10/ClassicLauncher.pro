QT += cascades
CONFIG += qt warn_on
TARGET = ClassicLauncher
TEMPLATE = app
LIBS += -lbbsystem
DESTDIR = $$OUT_PWD/../armle-v7

SOURCES += src/main.cpp \
           src/applicationui.cpp

HEADERS += src/applicationui.hpp

# Cascades QML and resources are packaged as BAR assets by bar-descriptor.xml.
