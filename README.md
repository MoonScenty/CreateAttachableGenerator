# Create: Attachable Generator

Create의 회전 동력으로 FE를 생성해 저장하고, Config에서 허용한 블록에만 공급하는 NeoForge 애드온입니다.

## 요구 사항

| 항목 | 버전 |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.219 이상 |
| Create | 6.0.10 이상, 6.1.0 미만 |

## 설치

1. [Releases](https://github.com/MoonScenty/CreateAttachableGenerator/releases/latest)에서 jar 파일을 받습니다.
2. NeoForge가 설치된 Minecraft의 `mods` 폴더에 [Create](https://modrinth.com/mod/create)와 함께 넣습니다. 멀티플레이에서는 서버와 클라이언트 모두에 필요합니다.
3. [설정](#설정)의 `allowedBlocks`에 FE를 공급할 블록을 등록합니다.

## 부착형 발전기

- **1블록 발전기**: 블록 하나로 동작합니다. 앞면을 대상 블록에 붙이고, 뒷면으로 Create 회전 동력을 받습니다.
- **속도 비례 충전**: 회전 속도(RPM)가 빠를수록 FE가 더 빨리 차오릅니다.
- **추출 불가**: 파이프나 케이블 등 외부에서 저장된 FE를 빼낼 수 없습니다.
- **허용 목록 기반 공급**: 앞면에 닿은 블록이 Config에 등록되어 있을 때만 FE를 전달합니다.
- **전송량 무제한**: 매 틱 저장된 FE 전부를 전달하려고 시도합니다. 실제 전달량은 받는 블록의 입력 한도에 따릅니다.

대상 블록을 클릭해 설치하면 앞면이 그 블록을 향합니다. 축의 끝을 클릭해 설치하면 뒷면이 축에 연결됩니다. Create 렌치로 방향을 바꿀 수 있고, 고글을 쓰면 저장량과 발전량이 보입니다.

발전기를 부수면 저장된 FE는 사라집니다.

### 조합법

|   |   |   |
| --- | --- | --- |
|  | 전자관 |  |
| 구리 주괴 | 황동 케이스 | 구리 주괴 |
|  | 축 |  |

## 설정

서버 설정이며 파일은 `config/createattachablegenerator-server.toml`입니다. 월드에 들어간 상태에서는 게임 내 모드 설정 화면에서도 바꿀 수 있습니다.

> `allowedBlocks`의 기본값은 비어 있습니다. 블록을 등록해야 FE가 공급됩니다.

| 항목 | 기본값 | 설명 |
| --- | --- | --- |
| `allowedBlocks` | `[]` | FE를 공급할 블록. 블록 ID 또는 `#`으로 시작하는 블록 태그 |
| `capacity` | `100000` | 저장할 수 있는 FE |
| `fePerTickPerRpm` | `1.0` | 1 RPM마다 매 틱 생성하는 FE (256 RPM이면 256 FE/t) |
| `stressImpact` | `8.0` | 1 RPM마다 발생하는 피로도 부하(SU) |

```toml
allowedBlocks = ["examplemod:machine", "#examplemod:machines"]
```

등록한 블록은 FE를 받을 수 있는 블록(NeoForge 에너지 기능 지원)이어야 합니다.

## 개발 환경

JDK 21을 사용합니다. Windows에서는 `./gradlew` 대신 `.\gradlew.bat`을 사용하세요.

```bash
./gradlew build              # 빌드 (결과물: build/libs)
./gradlew runGameTestServer  # 게임 테스트 실행
./gradlew runClient          # 개발용 클라이언트 실행
./gradlew runServer          # 개발용 서버 실행
```

### 릴리즈

`gradle.properties`의 `mod_version`을 갱신해 커밋한 뒤, 변경 내용을 메시지로 적은 같은 버전의 태그를 푸시합니다. GitHub Actions가 빌드와 게임 테스트를 거쳐 릴리즈를 만들고, 태그 메시지를 릴리즈 설명으로 사용합니다.

```bash
git tag -a v0.2.0 -m "변경 내용"
git push origin v0.2.0
```

## 라이선스

[MIT License](LICENSE)
