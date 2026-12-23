# Create: Attachable Generator

Create의 회전 동력으로 FE를 생성해 저장하고, Config에서 허용한 블록에만 공급하는 NeoForge 애드온입니다.

> **개발 초기 단계입니다.** 현재는 프로젝트 기본 구조만 있으며, 아래 기능은 아직 구현되지 않았습니다.

## 계획된 기능

- **1블록 발전기**: 블록 하나로 동작하며, 뒷면으로 Create 회전 동력을 받습니다.
- **속도 비례 충전**: 회전 속도(RPM)가 빠를수록 FE가 더 빨리 차오릅니다.
- **추출 불가**: 파이프나 케이블 등 외부에서 저장된 FE를 빼낼 수 없습니다.
- **허용 목록 기반 공급**: Config에 등록된 블록에만 FE를 전달합니다.
- **전송량 무제한**: 허용된 블록에 FE를 전달하는 양에는 제한이 없습니다.

## 요구 사항

| 항목 | 버전 |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.219 이상 |
| Create | 6.0.10 이상, 6.1.0 미만 |

## 개발 환경

JDK 21을 사용합니다. Windows에서는 `./gradlew` 대신 `.\gradlew.bat`을 사용하세요.

```bash
./gradlew build      # 빌드 (결과물: build/libs)
./gradlew runClient  # 개발용 클라이언트 실행
./gradlew runServer  # 개발용 서버 실행
```

## 라이선스

[MIT License](LICENSE)
