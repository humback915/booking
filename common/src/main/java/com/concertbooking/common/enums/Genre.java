package com.concertbooking.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Genre {
  KPOP("K-POP", "K-POP 공연"),
  CONCERT("콘서트", "일반 콘서트"),
  MUSICAL("뮤지컬", "뮤지컬 공연"),
  THEATER("연극", "연극 공연"),
  CLASSIC("클래식", "클래식 공연"),
  SPORTS("스포츠", "스포츠 경기"),
  FESTIVAL("페스티벌", "페스티벌"),
  EXHIBITION("전시", "전시회"),
  ;

  private final String displayName;
  private final String description;
}
