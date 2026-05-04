# 스프링 IoC 컨테이너 클론 - v2

> 하드코딩을 제거하고, 어노테이션 기반 스캔 + Reflection을 활용하여
> 자동으로 Bean을 등록하고 의존성을 주입하는 IoC 컨테이너 구현

---

## 1️⃣ v1 vs v2 차이점

| | v1 | v2 |
|---|---|---|
| 빈 등록 | 직접 new로 하드코딩 | @Component 기반 자동 스캔 |
| 의존성 주입 | switch-case로 하드코딩 | 생성자 파라미터 기반 자동 주입 |
| 확장성 | 새 클래스마다 코드 추가 필요 | 어노테이션만 붙이면 자동 등록 |
| 싱글톤 | 없음 | beans Map으로 캐싱 |

---

## 2️⃣ ApplicationContext 구조

```java
public class ApplicationContext {
    private final String basePackage;
    private final Map beans = new HashMap<>();

    public void init() {
        // 1단계: 모든 빈 생성
        // 2단계: 의존성 주입
    }

    public  T genBean(String beanName) {
        return (T) beans.get(beanName);
    }
}
```

---

## 3️⃣ 동작 흐름
```
ApplicationContext 생성
↓
init() 호출
↓
Reflections로 @Component, @Service, @Repository, @Configuration 스캔
↓
1단계: 스캔된 클래스 인스턴스 생성 후 beans Map에 등록
↓
2단계: 생성자 파라미터 타입 기반으로 의존성 찾아서 필드에 주입
↓
genBean() 호출 시 beans Map에서 꺼내서 반환 (싱글톤)

```
---

## 4️⃣ 핵심 기술 요소

- `@Component`, `@Service`, `@Repository` 어노테이션 기반 자동 등록
- `Reflections` 라이브러리를 활용한 패키지 스캔
- `Reflection`을 통한 생성자 호출 및 `private final` 필드 접근
- 빈 생성과 의존성 주입을 2단계로 분리하여 순서 문제 해결
- `beans` Map을 통한 싱글톤 캐싱
