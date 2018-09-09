%define release      1
%define version      1.1

Name:                reaction-worker
Version:             %{version}
Release:             %{release}%{?dist}
Summary:             Reaction Worker

Group:               Applications/System
License:             Restricted
URL:                 https://reaction-engine.bitbucket.io/

Packager:            Viktor Horvath

Prefix:              /local/reaction/worker-%{version}
BuildArchitectures:  noarch

%description
Reaction Worker


%prep


%build
pwd


%install
rm -rf $RPM_BUILD_ROOT
mkdir -p $RPM_BUILD_ROOT/local/reaction/worker-%{version}
unzip %{_sourcedir}/worker-1.0.zip -d $RPM_BUILD_ROOT/local/reaction/worker-%{version}


%clean
rm -rf $RPM_BUILD_ROOT


%post
chmod a+x $RPM_INSTALL_PREFIX/worker-1.0/manage_*.sh


%files
%dir /local/reaction/worker-%{version}/worker-1.0/conf
%dir /local/reaction/worker-%{version}/worker-1.0/logs
%dir /local/reaction/worker-%{version}/worker-1.0/lib
%dir /local/reaction/worker-%{version}/worker-1.0/security
%dir /local/reaction/worker-%{version}/worker-1.0
%dir /local/reaction/worker-%{version}
/local/reaction/worker-%{version}/worker-1.0/conf/logback.xml
/local/reaction/worker-%{version}/worker-1.0/conf/worker.yml
/local/reaction/worker-%{version}/worker-1.0/lib/aopalliance-1.0.jar
/local/reaction/worker-%{version}/worker-1.0/lib/common-1.0.jar
/local/reaction/worker-%{version}/worker-1.0/lib/commons-codec-1.9.jar
/local/reaction/worker-%{version}/worker-1.0/lib/commons-daemon-1.0.15.jar
/local/reaction/worker-%{version}/worker-1.0/lib/commons-io-2.5.jar
/local/reaction/worker-%{version}/worker-1.0/lib/commons-logging-1.2.jar
/local/reaction/worker-%{version}/worker-1.0/lib/httpclient-4.5.2.jar
/local/reaction/worker-%{version}/worker-1.0/lib/httpcore-4.4.4.jar
/local/reaction/worker-%{version}/worker-1.0/lib/jackson-annotations-2.6.0.jar
/local/reaction/worker-%{version}/worker-1.0/lib/jackson-core-2.6.5.jar
/local/reaction/worker-%{version}/worker-1.0/lib/jackson-databind-2.6.5.jar
/local/reaction/worker-%{version}/worker-1.0/lib/junit-4.12.jar
/local/reaction/worker-%{version}/worker-1.0/lib/logback-classic-1.1.7.jar
/local/reaction/worker-%{version}/worker-1.0/lib/logback-core-1.1.7.jar
/local/reaction/worker-%{version}/worker-1.0/lib/lombok-1.16.6.jar
/local/reaction/worker-%{version}/worker-1.0/lib/reaction-worker-1.0.jar
/local/reaction/worker-%{version}/worker-1.0/lib/slf4j-api-1.7.21.jar
/local/reaction/worker-%{version}/worker-1.0/lib/snakeyaml-1.8.jar
/local/reaction/worker-%{version}/worker-1.0/lib/spring-aop-4.2.4.RELEASE.jar
/local/reaction/worker-%{version}/worker-1.0/lib/spring-beans-4.2.4.RELEASE.jar
/local/reaction/worker-%{version}/worker-1.0/lib/spring-context-4.2.4.RELEASE.jar
/local/reaction/worker-%{version}/worker-1.0/lib/spring-core-4.2.4.RELEASE.jar
/local/reaction/worker-%{version}/worker-1.0/lib/spring-expression-4.2.4.RELEASE.jar
/local/reaction/worker-%{version}/worker-1.0/lib/spring-web-4.2.4.RELEASE.jar
/local/reaction/worker-%{version}/worker-1.0/manage_executor.bat
/local/reaction/worker-%{version}/worker-1.0/manage_executor.sh
/local/reaction/worker-%{version}/worker-1.0/manage_reader.bat
/local/reaction/worker-%{version}/worker-1.0/manage_reader.sh
/local/reaction/worker-%{version}/worker-1.0/prunsrv.exe
/local/reaction/worker-%{version}/worker-1.0/security/credential


%changelog

