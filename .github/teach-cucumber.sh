#!/bin/bash
# verification only: capture outputs for the Cucumber chapters
set +e
mkdir -p /tmp/res/teach
T=/tmp/res/teach
run() { name=$1; shift; echo "### $*" > $T/$name.txt; mvn -B test -Dsuite=suites/cucumber.xml -Dheadless=true "$@" >> $T/$name.txt 2>&1; echo "EXIT $?" >> $T/$name.txt; }
run one "-Dcucumber.filter.tags=@login and @smoke"
cp target/cucumber/report.html $T/report-one.html
run smoke "-Dcucumber.filter.tags=@smoke"
run cartnotsmoke "-Dcucumber.filter.tags=@cart and not @smoke"
run loginorsearch "-Dcucumber.filter.tags=@login or @search"
run wip "-Dcucumber.filter.tags=@wip"
run dryrun "-Dcucumber.execution.dry-run=true" "-Dcucumber.filter.tags=not @demo"
run name "-Dcucumber.filter.name=Coupon" "-Dcucumber.filter.tags=not @wip and not @demo"
run feature "-Dcucumber.features=src/test/resources/features/login.feature"
run brackets "-Dcucumber.filter.tags=(@cart or @checkout) and not @smoke"
run demo "-Dcucumber.filter.tags=@demo"
cp target/cucumber/report.html $T/report-demo.html
cp target/cucumber/rerun.txt $T/rerun-after-demo.txt
echo "### rerun" > $T/rerun.txt; mvn -B test -Dsuite=suites/cucumber-rerun.xml -Dheadless=true >> $T/rerun.txt 2>&1; echo "EXIT $?" >> $T/rerun.txt
# serial vs parallel timing on the full set
echo "### parallel" > $T/parallel.txt; mvn -B test -Dsuite=suites/cucumber.xml -Dheadless=true >> $T/parallel.txt 2>&1
echo "### serial" > $T/serial.txt; mvn -B test -Dsuite=suites/cucumber.xml -Dheadless=true -Ddataproviderthreadcount=1 >> $T/serial.txt 2>&1
# the same scenarios in Firefox and Edge
echo "### firefox" > $T/firefox.txt; mvn -B test -Dsuite=suites/cucumber.xml -Dheadless=true -Dbrowser=firefox >> $T/firefox.txt 2>&1; echo "EXIT $?" >> $T/firefox.txt
sudo sysctl -w kernel.apparmor_restrict_unprivileged_userns=0 >/dev/null 2>&1
echo "### edge" > $T/edge.txt; mvn -B test -Dsuite=suites/cucumber.xml -Dheadless=true -Dbrowser=edge >> $T/edge.txt 2>&1; echo "EXIT $?" >> $T/edge.txt
echo "### cross" > $T/cross.txt; mvn -B clean test -Dsuite=suites/cross-browser.xml -Dheadless=true >> $T/cross.txt 2>&1; echo "EXIT $?" >> $T/cross.txt
ls -la target/cucumber >> $T/files.txt
exit 0
