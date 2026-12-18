#!/bin/sh
APP_HOME=$(cd "$(dirname "$0")" >/dev/null 2>&1 && pwd)
CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar
exec "${JAVA_HOME:+$JAVA_HOME/bin/}"java -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
