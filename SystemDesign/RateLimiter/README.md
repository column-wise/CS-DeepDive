# Rate Limiter

가상 면접 사례로 배우는 대규모 시스템 설계 기초 1권의 4장(처리율 제한 장치의 설계) [참고](https://github.com/Dev-Book-Shelf/System-Design-Interview/tree/main/chapter04%20(%EC%B2%98%EB%A6%AC%EC%9C%A8%20%EC%A0%9C%ED%95%9C%20%EC%9E%A5%EC%B9%98%EC%9D%98%20%EC%84%A4%EA%B3%84))  
개발자를 위한 레디스 4장(레디스 자료구조 활용 사례)

를 읽고 구현해본 처리율 제한 장치.

책에서 내용을 읽을 때부터 여러 처리율 제한 알고리즘을 전략 패턴으로 구현해서 주입받으면 좋겠다는 생각이 들어  
ratelimiter/limiter/core/RateLimiter 인터페이스를 만들고,

각각의 처리율 제한 알고리즘(토큰 버킷, 누출 버킷, 고정 윈도 카운터 알고리즘 등)을 구현한 ratelimiter/limiter/algorithm/*Limiter는  
이 인터페이스를 구현,  

@RateLimited AOP 에서 구체적인 처리율 제한 알고리즘을 호출하여 서버가 요청을 처리할 수 있는지 판별할 수 있도록 했음.


## AOP 호출 흐름
`@RateLimited` 어노테이션이 적용된 method가 받은 요청은  
AOP가 인터셉트하여 RateLimiter 인터페이스의 'allow()' 메서드르 호출.

```mermaid
sequenceDiagram
    participant Client
    participant Controller
    participant RateLimitAspect
    participant RateLimiter
    participant Redis
    Client->>Controller: 요청 전송 (@RateLimited)
    Controller->>RateLimitAspect: AOP 인터셉트
    RateLimitAspect->>RateLimiter: allow() 호출
    RateLimiter->>Redis: 요청 횟수/토큰 상태 조회
    Redis-->>RateLimiter: 데이터 반환
    RateLimiter-->>RateLimitAspect: 허용/차단 여부 반환
    alt 허용
        RateLimitAspect-->>Controller: 원래 메서드 실행
        Controller-->>Client: 응답 반환
    else 차단
        RateLimitAspect-->>Client: TooManyRequestException (429)
    end
```

## 확장성
RateLimiter 인터페이스를 기반으로 새로운 처리율 제한 알고리즘을 추가할 수 있어  
유연한 확장, 유지보수 가능