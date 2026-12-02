# JPetStore PostgreSQL 개발 환경

## 준비

- 팀에서 사용할 PostgreSQL 서버 버전과 호스트·포트·DB·계정을 확인한다. SQL 적용에는 `psql`이 필요하다.
- 빌드와 테스트에는 JDK 21 및 Maven 3.9 환경을 사용할 수 있다. 웹 실행에는 프로젝트의 Cargo Tomcat 9 프로필 또는 로컬 Tomcat 9를 사용한다.
- 개발용 DB와 쓰기 테스트 전용 DB를 구분한다. 기존 데이터가 있는 DB는 백업하고 스키마와 데이터 이관 계획을 먼저 검토한다.

## 데이터베이스 생성 및 초기화

관리 권한이 있는 계정으로 `psql`에 접속한다. 아래 이름은 예시이며 팀에서 승인한 전용 개발 또는 테스트 DB와 계정 이름으로 바꾼다. `\password`는 입력을 프롬프트로 받는다.

```sql
CREATE ROLE local_jpet_role LOGIN;
\password local_jpet_role
CREATE DATABASE local_jpet_db OWNER local_jpet_role ENCODING 'UTF8';
```

저장소 루트의 PowerShell에서 접속 대상을 지정하고 먼저 확인한다. 초기화 계정에는 대상 스키마에서 객체를 생성할 권한이 필요하다. SQL과 애플리케이션이 같은 스키마를 사용하도록 확인한다.

```powershell
$env:PGHOST = '<호스트>'
$env:PGPORT = '<포트>'
$env:PGDATABASE = '<데이터베이스명>'
$env:PGUSER = '<초기화 계정>'
psql -X -c 'SELECT current_database(), current_user, current_schema(), version()'
```

새 빈 DB에서 스키마를 한 번 만들고 성공한 다음 초기 데이터를 별도로 적용한다. 두 파일은 각각 트랜잭션으로 실행되며 `ON_ERROR_STOP`은 오류가 발생하면 스크립트 실행을 중단한다.

```powershell
psql -X -v ON_ERROR_STOP=1 -f src/main/resources/database/jpetstore-postgresql-schema.sql
# 첫 명령이 성공한 뒤 실행
psql -X -v ON_ERROR_STOP=1 -f src/main/resources/database/jpetstore-postgresql-dataload.sql
```

기존 테이블이 있으면 스키마 생성이 실패하고 해당 트랜잭션이 롤백된다. 개발용 시드는 동일 PK를 건너뛰며 기존 가격·재고·주문 번호를 덮어쓰지 않는다. 시드에는 기존 데모 로그인 계정이 포함되어 있으므로 로컬 개발 및 격리 테스트에만 사용한다. 실제 회원·주문 데이터나 별도 환경의 팀 데이터 이관은 백업, ID 충돌 및 주문 번호 검토가 필요한 별도 작업이다.

## 애플리케이션 실행

Tomcat을 실행할 셸에서 환경변수를 설정한다. 연결 URL에는 비밀번호를 넣지 않는다. 암호 파일이나 환경변수 값을 Git에 저장하지 않는다. 애플리케이션 계정에는 대상 스키마 사용 권한과 기존 기능에 필요한 테이블 조회·삽입·수정 권한이 필요하다.

```powershell
$env:JPETSTORE_DB_URL = 'jdbc:postgresql://<호스트>:<포트>/<데이터베이스명>'
$env:JPETSTORE_DB_USER = '<애플리케이션 계정>'
$env:JPETSTORE_DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'DB password' -AsSecureString)).Password
mvn package
mvn cargo:run -Ptomcat9
```

Cargo 기본 설정에서 `http://localhost:8080/jpetstore/`를 연다. 로컬 Tomcat을 직접 사용하는 경우 같은 환경변수를 상속한 상태에서 `target/jpetstore.war`를 배포한다.

Docker Compose는 웹 컨테이너만 실행한다. 호스트 셸에서 같은 환경변수를 설정하되 JDBC 호스트는 컨테이너에서 접속 가능한 주소를 사용한다. Windows·macOS의 Docker Desktop에서 호스트 DB에 접속할 때 사용할 수 있는 주소는 `host.docker.internal`이다. PostgreSQL이 그 주소에서 오는 접속을 허용하는지는 환경 관리자에게 확인한다.

```powershell
docker compose config --quiet
docker compose up --build -d
```

## 검증

- `mvn test` 또는 `mvn package`는 기존 단위 테스트와 HSQLDB Mapper 테스트를 실행한다.
- Chrome과 사용 가능한 ChromeDriver 환경에서, 새로 초기화한 격리 PostgreSQL 테스트 DB를 JDBC 환경변수로 지정한 뒤 `mvn verify -Ptomcat9`를 실행한다. 기존 화면 통합 테스트는 회원과 주문을 생성하므로 반복 실행에도 새 테스트 DB를 사용한다.
- 새 DB에는 13개 테이블과 카테고리 5개, 상품 16개, ITEM 28개, 재고 28개, 공급업체 2개가 들어 있어야 한다. 초기 주문 번호는 1000이다. 시드를 재적용해 행 수와 기존 재고·주문 번호가 유지되는지 확인한다.
- 카테고리에서 상품 목록을 열고 상품명을 검색한다. 상품과 ITEM 상세를 확인한 뒤 개발용 계정으로 로그인하여 장바구니 추가·수량 변경·삭제를 확인한다. 주문 확정 전후에 해당 ITEM의 `inventory.qty`를 비교하고 `orders`, `orderstatus`, `lineitem`의 주문 기록을 확인한다. Tomcat만 재시작한 뒤 같은 주문과 재고를 다시 조회한다.

## HSQLDB와의 차이

실행용 WAR는 PostgreSQL JDBC를 사용한다. HSQLDB 드라이버는 테스트 범위에 있으며 원본 SQL 세 파일도 보존한다. 애플리케이션 시작 시 SQL을 자동 적용하지 않으므로 재시작해도 기존 DB의 데이터가 유지된다.

PostgreSQL의 스키마는 기존 PK·FK·인덱스·NULL 허용 여부를 유지한다. 가격과 금액은 `decimal(10,2)`이고 주문일 및 주문 상태 날짜는 원본과 같은 `date`다. 주문 목록과 상세를 조회할 때는 JDBC가 기존 Java `LocalDateTime` 필드에 매핑할 수 있도록 주문일을 자정의 `timestamp`로 읽는다. 인용하지 않은 식별자는 PostgreSQL에서 소문자로 처리되므로 기존 Mapper의 대문자 SQL과 함께 사용할 수 있다. 주문 번호는 기존 `sequence` 테이블의 `ordernum` 행을 트랜잭션에서 잠그고 증가시킨다.
