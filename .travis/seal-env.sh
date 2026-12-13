# Sourced from .travis.yml before_install and from .github/workflows/seal-build.yml.
# - SEAL_JDK=7: Travis has no openjdk7 any more, so install Zulu 7 and point JAVA_HOME at it.
#   Zulu 7's cacerts is too old for Maven Central's TLS chain, so reuse the base JDK 8 cacerts.
# - Every leg: Maven 3.8.8, because the image's Maven 3.9.x cannot run on JDK 7.

SEAL_ZULU7="zulu7.56.0.11-ca-jdk7.0.352-linux_x64"
SEAL_MAVEN_VERSION="3.8.8"

if [ "${SEAL_JDK:-8}" = "7" ]; then
  SEAL_BASE_CACERTS="$(find -L "$JAVA_HOME" -name cacerts -type f | head -n 1)"
  mkdir -p /tmp/zulu-jdk
  curl -fsSL --retry 5 "https://cdn.azul.com/zulu/bin/${SEAL_ZULU7}.tar.gz" \
    | tar -xz --strip-components=1 -C /tmp/zulu-jdk
  cp "$SEAL_BASE_CACERTS" /tmp/zulu-jdk/jre/lib/security/cacerts
  export JAVA_HOME=/tmp/zulu-jdk
  export PATH="$JAVA_HOME/bin:$PATH"
  export MAVEN_OPTS="-Dhttps.protocols=TLSv1.2 -XX:MaxPermSize=512m -Xmx1g"
fi

mkdir -p /tmp/seal-maven
for base in https://dlcdn.apache.org/maven https://archive.apache.org/dist/maven; do
  if curl -fsSL --retry 3 "${base}/maven-3/${SEAL_MAVEN_VERSION}/binaries/apache-maven-${SEAL_MAVEN_VERSION}-bin.tar.gz" \
      | tar -xz --strip-components=1 -C /tmp/seal-maven; then
    break
  fi
done
export M2_HOME=/tmp/seal-maven
export MAVEN_HOME=/tmp/seal-maven
export PATH="/tmp/seal-maven/bin:$PATH"

java -version
mvn -v
