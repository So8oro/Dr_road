#!/bin/sh

echo "[INFO] Waiting for Elasticsearch to be ready..."

until curl -s http://elasticsearch:9200/_cluster/health | grep -q '"status":"green"\|"status":"yellow"'; do
  sleep 2
  echo -n "."
done

echo ""
echo "[INFO] Elasticsearch is up. Creating index and inserting region data..."

curl -s -XPUT "http://elasticsearch:9200/region-index" -H "Content-Type: application/json" -d '
{
  "settings": {
    "analysis": {
      "filter": {
        "autocomplete_filter": {
          "type": "edge_ngram",
          "min_gram": 1,
          "max_gram": 20
        }
      },
      "analyzer": {
        "autocomplete_analyzer": {
          "type": "custom",
          "tokenizer": "standard",
          "filter": [
            "lowercase",
            "autocomplete_filter"
          ]
        },
        "autocomplete_search_analyzer": {
          "type": "custom",
          "tokenizer": "standard",
          "filter": ["lowercase"]
        }
      }
    }
  },
  "mappings": {
    "properties": {
      "province": {
        "type": "text",
        "analyzer": "autocomplete_analyzer",
        "search_analyzer": "autocomplete_search_analyzer",
        "fields": {
          "keyword": {
            "type": "keyword"
          }
        }
      },
      "city": {
        "type": "text",
        "analyzer": "autocomplete_analyzer",
        "search_analyzer": "autocomplete_search_analyzer",
        "fields": {
          "keyword": {
            "type": "keyword"
          }
        }
      },
      "district": {
        "type": "text",
        "analyzer": "autocomplete_analyzer",
        "search_analyzer": "autocomplete_search_analyzer",
        "fields": {
          "keyword": {
            "type": "keyword"
          }
        }
      }
    }
  }
}'

curl -XPOST "http://elasticsearch:9200/region-index/_bulk" \
  -H "Content-Type: application/x-ndjson" \
  --data-binary $'
{ "index": { "_id": 1 } }
{ "province": "서울특별시", "city": "종로구", "district": "청운동" }
{ "index": { "_id": 2 } }
{ "province": "서울특별시", "city": "종로구", "district": "신교동" }
{ "index": { "_id": 3 } }
{ "province": "서울특별시", "city": "종로구", "district": "궁정동" }
{ "index": { "_id": 4 } }
{ "province": "서울특별시", "city": "종로구", "district": "효자동" }
{ "index": { "_id": 5 } }
{ "province": "서울특별시", "city": "종로구", "district": "창성동" }
{ "index": { "_id": 6 } }
{ "province": "서울특별시", "city": "종로구", "district": "통의동" }
{ "index": { "_id": 7 } }
{ "province": "서울특별시", "city": "종로구", "district": "적선동" }
{ "index": { "_id": 8 } }
{ "province": "서울특별시", "city": "종로구", "district": "통인동" }
{ "index": { "_id": 9 } }
{ "province": "서울특별시", "city": "종로구", "district": "누상동" }
{ "index": { "_id": 10 } }
{ "province": "서울특별시", "city": "종로구", "district": "누하동" }
{ "index": { "_id": 11 } }
{ "province": "서울특별시", "city": "종로구", "district": "옥인동" }
{ "index": { "_id": 12 } }
{ "province": "서울특별시", "city": "종로구", "district": "체부동" }
{ "index": { "_id": 13 } }
{ "province": "서울특별시", "city": "종로구", "district": "필운동" }
{ "index": { "_id": 14 } }
{ "province": "서울특별시", "city": "종로구", "district": "내자동" }
{ "index": { "_id": 15 } }
{ "province": "서울특별시", "city": "종로구", "district": "사직동" }
{ "index": { "_id": 16 } }
{ "province": "서울특별시", "city": "종로구", "district": "도렴동" }
{ "index": { "_id": 17 } }
{ "province": "서울특별시", "city": "종로구", "district": "당주동" }
{ "index": { "_id": 18 } }
{ "province": "서울특별시", "city": "종로구", "district": "내수동" }
{ "index": { "_id": 19 } }
{ "province": "서울특별시", "city": "종로구", "district": "세종로" }
{ "index": { "_id": 20 } }
{ "province": "서울특별시", "city": "종로구", "district": "신문로1가" }
{ "index": { "_id": 21 } }
{ "province": "서울특별시", "city": "종로구", "district": "신문로2가" }
{ "index": { "_id": 22 } }
{ "province": "서울특별시", "city": "종로구", "district": "청진동" }
{ "index": { "_id": 23 } }
{ "province": "서울특별시", "city": "종로구", "district": "서린동" }
{ "index": { "_id": 24 } }
{ "province": "서울특별시", "city": "종로구", "district": "수송동" }
{ "index": { "_id": 25 } }
{ "province": "서울특별시", "city": "종로구", "district": "중학동" }
{ "index": { "_id": 26 } }
{ "province": "서울특별시", "city": "종로구", "district": "종로1가" }
{ "index": { "_id": 27 } }
{ "province": "서울특별시", "city": "종로구", "district": "공평동" }
{ "index": { "_id": 28 } }
{ "province": "서울특별시", "city": "종로구", "district": "관훈동" }
{ "index": { "_id": 29 } }
{ "province": "서울특별시", "city": "종로구", "district": "견지동" }
{ "index": { "_id": 30 } }
{ "province": "서울특별시", "city": "종로구", "district": "와룡동" }
{ "index": { "_id": 31 } }
{ "province": "서울특별시", "city": "종로구", "district": "권농동" }
{ "index": { "_id": 32 } }
{ "province": "서울특별시", "city": "종로구", "district": "운니동" }
{ "index": { "_id": 33 } }
{ "province": "서울특별시", "city": "종로구", "district": "익선동" }
{ "index": { "_id": 34 } }
{ "province": "서울특별시", "city": "종로구", "district": "경운동" }
{ "index": { "_id": 35 } }
{ "province": "서울특별시", "city": "종로구", "district": "관철동" }
{ "index": { "_id": 36 } }
{ "province": "서울특별시", "city": "종로구", "district": "인사동" }
{ "index": { "_id": 37 } }
{ "province": "서울특별시", "city": "종로구", "district": "낙원동" }
{ "index": { "_id": 38 } }
{ "province": "서울특별시", "city": "종로구", "district": "종로2가" }
{ "index": { "_id": 39 } }
{ "province": "서울특별시", "city": "종로구", "district": "팔판동" }
{ "index": { "_id": 40 } }
{ "province": "서울특별시", "city": "종로구", "district": "삼청동" }
{ "index": { "_id": 41 } }
{ "province": "서울특별시", "city": "종로구", "district": "안국동" }
{ "index": { "_id": 42 } }
{ "province": "서울특별시", "city": "종로구", "district": "소격동" }
{ "index": { "_id": 43 } }
{ "province": "서울특별시", "city": "종로구", "district": "화동" }
{ "index": { "_id": 44 } }
{ "province": "서울특별시", "city": "종로구", "district": "사간동" }
{ "index": { "_id": 45 } }
{ "province": "서울특별시", "city": "종로구", "district": "송현동" }
{ "index": { "_id": 46 } }
{ "province": "서울특별시", "city": "종로구", "district": "가회동" }
{ "index": { "_id": 47 } }
{ "province": "서울특별시", "city": "종로구", "district": "재동" }
{ "index": { "_id": 48 } }
{ "province": "서울특별시", "city": "종로구", "district": "계동" }
{ "index": { "_id": 49 } }
{ "province": "서울특별시", "city": "종로구", "district": "원서동" }
{ "index": { "_id": 50 } }
{ "province": "서울특별시", "city": "종로구", "district": "훈정동" }
{ "index": { "_id": 51 } }
{ "province": "서울특별시", "city": "종로구", "district": "묘동" }
{ "index": { "_id": 52 } }
{ "province": "서울특별시", "city": "종로구", "district": "봉익동" }
{ "index": { "_id": 53 } }
{ "province": "서울특별시", "city": "종로구", "district": "돈의동" }
{ "index": { "_id": 54 } }
{ "province": "서울특별시", "city": "종로구", "district": "장사동" }
{ "index": { "_id": 55 } }
{ "province": "서울특별시", "city": "종로구", "district": "관수동" }
{ "index": { "_id": 56 } }
{ "province": "서울특별시", "city": "종로구", "district": "종로3가" }
{ "index": { "_id": 57 } }
{ "province": "서울특별시", "city": "종로구", "district": "인의동" }
{ "index": { "_id": 58 } }
{ "province": "서울특별시", "city": "종로구", "district": "예지동" }
{ "index": { "_id": 59 } }
{ "province": "서울특별시", "city": "종로구", "district": "원남동" }
{ "index": { "_id": 60 } }
{ "province": "서울특별시", "city": "종로구", "district": "연지동" }
{ "index": { "_id": 61 } }
{ "province": "서울특별시", "city": "종로구", "district": "종로4가" }
{ "index": { "_id": 62 } }
{ "province": "서울특별시", "city": "종로구", "district": "효제동" }
{ "index": { "_id": 63 } }
{ "province": "서울특별시", "city": "종로구", "district": "종로5가" }
{ "index": { "_id": 64 } }
{ "province": "서울특별시", "city": "종로구", "district": "종로6가" }
{ "index": { "_id": 65 } }
{ "province": "서울특별시", "city": "종로구", "district": "이화동" }
{ "index": { "_id": 66 } }
{ "province": "서울특별시", "city": "종로구", "district": "연건동" }
{ "index": { "_id": 67 } }
{ "province": "서울특별시", "city": "종로구", "district": "충신동" }
{ "index": { "_id": 68 } }
{ "province": "서울특별시", "city": "종로구", "district": "동숭동" }
{ "index": { "_id": 69 } }
{ "province": "서울특별시", "city": "종로구", "district": "혜화동" }
{ "index": { "_id": 70 } }
{ "province": "서울특별시", "city": "종로구", "district": "명륜1가" }
{ "index": { "_id": 71 } }
{ "province": "서울특별시", "city": "종로구", "district": "명륜2가" }
{ "index": { "_id": 72 } }
{ "province": "서울특별시", "city": "종로구", "district": "명륜4가" }
{ "index": { "_id": 73 } }
{ "province": "서울특별시", "city": "종로구", "district": "명륜3가" }
{ "index": { "_id": 74 } }
{ "province": "서울특별시", "city": "종로구", "district": "창신동" }
{ "index": { "_id": 75 } }
{ "province": "서울특별시", "city": "종로구", "district": "숭인동" }
{ "index": { "_id": 76 } }
{ "province": "서울특별시", "city": "종로구", "district": "교남동" }
{ "index": { "_id": 77 } }
{ "province": "서울특별시", "city": "종로구", "district": "평동" }
{ "index": { "_id": 78 } }
{ "province": "서울특별시", "city": "종로구", "district": "송월동" }
{ "index": { "_id": 79 } }
{ "province": "서울특별시", "city": "종로구", "district": "홍파동" }
{ "index": { "_id": 80 } }
{ "province": "서울특별시", "city": "종로구", "district": "교북동" }
{ "index": { "_id": 81 } }
{ "province": "서울특별시", "city": "종로구", "district": "행촌동" }
{ "index": { "_id": 82 } }
{ "province": "서울특별시", "city": "종로구", "district": "구기동" }
{ "index": { "_id": 83 } }
{ "province": "서울특별시", "city": "종로구", "district": "평창동" }
{ "index": { "_id": 84 } }
{ "province": "서울특별시", "city": "종로구", "district": "부암동" }
{ "index": { "_id": 85 } }
{ "province": "서울특별시", "city": "종로구", "district": "홍지동" }
{ "index": { "_id": 86 } }
{ "province": "서울특별시", "city": "종로구", "district": "신영동" }
{ "index": { "_id": 87 } }
{ "province": "서울특별시", "city": "종로구", "district": "무악동" }
{ "index": { "_id": 88 } }
{ "province": "서울특별시", "city": "중구", "district": "무교동" }
{ "index": { "_id": 89 } }
{ "province": "서울특별시", "city": "중구", "district": "다동" }
{ "index": { "_id": 90 } }
{ "province": "서울특별시", "city": "중구", "district": "태평로1가" }
{ "index": { "_id": 91 } }
{ "province": "서울특별시", "city": "중구", "district": "을지로1가" }
{ "index": { "_id": 92 } }
{ "province": "서울특별시", "city": "중구", "district": "을지로2가" }
{ "index": { "_id": 93 } }
{ "province": "서울특별시", "city": "중구", "district": "남대문로1가" }
{ "index": { "_id": 94 } }
{ "province": "서울특별시", "city": "중구", "district": "삼각동" }
{ "index": { "_id": 95 } }
{ "province": "서울특별시", "city": "중구", "district": "수하동" }
{ "index": { "_id": 96 } }
{ "province": "서울특별시", "city": "중구", "district": "장교동" }
{ "index": { "_id": 97 } }
{ "province": "서울특별시", "city": "중구", "district": "수표동" }
{ "index": { "_id": 98 } }
{ "province": "서울특별시", "city": "중구", "district": "소공동" }
{ "index": { "_id": 99 } }
{ "province": "서울특별시", "city": "중구", "district": "남창동" }
{ "index": { "_id": 100 } }
{ "province": "서울특별시", "city": "중구", "district": "북창동" }
{ "index": { "_id": 101 } }
{ "province": "서울특별시", "city": "중구", "district": "태평로2가" }
{ "index": { "_id": 102 } }
{ "province": "서울특별시", "city": "중구", "district": "남대문로2가" }
{ "index": { "_id": 103 } }
{ "province": "서울특별시", "city": "중구", "district": "남대문로3가" }
{ "index": { "_id": 104 } }
{ "province": "서울특별시", "city": "중구", "district": "남대문로4가" }
{ "index": { "_id": 105 } }
{ "province": "서울특별시", "city": "중구", "district": "남대문로5가" }
{ "index": { "_id": 106 } }
{ "province": "서울특별시", "city": "중구", "district": "봉래동1가" }
{ "index": { "_id": 107 } }
{ "province": "서울특별시", "city": "중구", "district": "봉래동2가" }
{ "index": { "_id": 108 } }
{ "province": "서울특별시", "city": "중구", "district": "회현동1가" }
{ "index": { "_id": 109 } }
{ "province": "서울특별시", "city": "중구", "district": "회현동2가" }
{ "index": { "_id": 110 } }
{ "province": "서울특별시", "city": "중구", "district": "회현동3가" }
{ "index": { "_id": 111 } }
{ "province": "서울특별시", "city": "중구", "district": "충무로1가" }
{ "index": { "_id": 112 } }
{ "province": "서울특별시", "city": "중구", "district": "충무로2가" }
{ "index": { "_id": 113 } }
{ "province": "서울특별시", "city": "중구", "district": "명동1가" }
{ "index": { "_id": 114 } }
{ "province": "서울특별시", "city": "중구", "district": "명동2가" }
{ "index": { "_id": 115 } }
{ "province": "서울특별시", "city": "중구", "district": "남산동1가" }
{ "index": { "_id": 116 } }
{ "province": "서울특별시", "city": "중구", "district": "남산동2가" }
{ "index": { "_id": 117 } }
{ "province": "서울특별시", "city": "중구", "district": "남산동3가" }
{ "index": { "_id": 118 } }
{ "province": "서울특별시", "city": "중구", "district": "저동1가" }
{ "index": { "_id": 119 } }
{ "province": "서울특별시", "city": "중구", "district": "충무로4가" }
{ "index": { "_id": 120 } }
{ "province": "서울특별시", "city": "중구", "district": "충무로5가" }
{ "index": { "_id": 121 } }
{ "province": "서울특별시", "city": "중구", "district": "인현동2가" }
{ "index": { "_id": 122 } }
{ "province": "서울특별시", "city": "중구", "district": "예관동" }
{ "index": { "_id": 123 } }
{ "province": "서울특별시", "city": "중구", "district": "묵정동" }
{ "index": { "_id": 124 } }
{ "province": "서울특별시", "city": "중구", "district": "필동1가" }
{ "index": { "_id": 125 } }
{ "province": "서울특별시", "city": "중구", "district": "필동2가" }
{ "index": { "_id": 126 } }
{ "province": "서울특별시", "city": "중구", "district": "필동3가" }
{ "index": { "_id": 127 } }
{ "province": "서울특별시", "city": "중구", "district": "남학동" }
{ "index": { "_id": 128 } }
{ "province": "서울특별시", "city": "중구", "district": "주자동" }
{ "index": { "_id": 129 } }
{ "province": "서울특별시", "city": "중구", "district": "예장동" }
{ "index": { "_id": 130 } }
{ "province": "서울특별시", "city": "중구", "district": "장충동1가" }
{ "index": { "_id": 131 } }
{ "province": "서울특별시", "city": "중구", "district": "장충동2가" }
{ "index": { "_id": 132 } }
{ "province": "서울특별시", "city": "중구", "district": "광희동1가" }
{ "index": { "_id": 133 } }
{ "province": "서울특별시", "city": "중구", "district": "광희동2가" }
{ "index": { "_id": 134 } }
{ "province": "서울특별시", "city": "중구", "district": "쌍림동" }
{ "index": { "_id": 135 } }
{ "province": "서울특별시", "city": "중구", "district": "을지로6가" }
{ "index": { "_id": 136 } }
{ "province": "서울특별시", "city": "중구", "district": "을지로7가" }
{ "index": { "_id": 137 } }
{ "province": "서울특별시", "city": "중구", "district": "을지로4가" }
{ "index": { "_id": 138 } }
{ "province": "서울특별시", "city": "중구", "district": "을지로5가" }
{ "index": { "_id": 139 } }
{ "province": "서울특별시", "city": "중구", "district": "주교동" }
{ "index": { "_id": 140 } }
{ "province": "서울특별시", "city": "중구", "district": "방산동" }
{ "index": { "_id": 141 } }
{ "province": "서울특별시", "city": "중구", "district": "오장동" }
{ "index": { "_id": 142 } }
{ "province": "서울특별시", "city": "중구", "district": "을지로3가" }
{ "index": { "_id": 143 } }
{ "province": "서울특별시", "city": "중구", "district": "입정동" }
{ "index": { "_id": 144 } }
{ "province": "서울특별시", "city": "중구", "district": "산림동" }
{ "index": { "_id": 145 } }
{ "province": "서울특별시", "city": "중구", "district": "충무로3가" }
{ "index": { "_id": 146 } }
{ "province": "서울특별시", "city": "중구", "district": "초동" }
{ "index": { "_id": 147 } }
{ "province": "서울특별시", "city": "중구", "district": "인현동1가" }
{ "index": { "_id": 148 } }
{ "province": "서울특별시", "city": "중구", "district": "저동2가" }
{ "index": { "_id": 149 } }
{ "province": "서울특별시", "city": "중구", "district": "신당동" }
{ "index": { "_id": 150 } }
{ "province": "서울특별시", "city": "중구", "district": "흥인동" }
{ "index": { "_id": 151 } }
{ "province": "서울특별시", "city": "중구", "district": "무학동" }
{ "index": { "_id": 152 } }
{ "province": "서울특별시", "city": "중구", "district": "황학동" }
{ "index": { "_id": 153 } }
{ "province": "서울특별시", "city": "중구", "district": "서소문동" }
{ "index": { "_id": 154 } }
{ "province": "서울특별시", "city": "중구", "district": "정동" }
{ "index": { "_id": 155 } }
{ "province": "서울특별시", "city": "중구", "district": "순화동" }
{ "index": { "_id": 156 } }
{ "province": "서울특별시", "city": "중구", "district": "의주로1가" }
{ "index": { "_id": 157 } }
{ "province": "서울특별시", "city": "중구", "district": "충정로1가" }
{ "index": { "_id": 158 } }
{ "province": "서울특별시", "city": "중구", "district": "중림동" }
{ "index": { "_id": 159 } }
{ "province": "서울특별시", "city": "중구", "district": "의주로2가" }
{ "index": { "_id": 160 } }
{ "province": "서울특별시", "city": "중구", "district": "만리동1가" }
{ "index": { "_id": 161 } }
{ "province": "서울특별시", "city": "중구", "district": "만리동2가" }
{ "index": { "_id": 162 } }
{ "province": "서울특별시", "city": "용산구", "district": "후암동" }
{ "index": { "_id": 163 } }
{ "province": "서울특별시", "city": "용산구", "district": "용산동2가" }
{ "index": { "_id": 164 } }
{ "province": "서울특별시", "city": "용산구", "district": "용산동4가" }
{ "index": { "_id": 165 } }
{ "province": "서울특별시", "city": "용산구", "district": "갈월동" }
{ "index": { "_id": 166 } }
{ "province": "서울특별시", "city": "용산구", "district": "남영동" }
{ "index": { "_id": 167 } }
{ "province": "서울특별시", "city": "용산구", "district": "용산동1가" }
{ "index": { "_id": 168 } }
{ "province": "서울특별시", "city": "용산구", "district": "동자동" }
{ "index": { "_id": 169 } }
{ "province": "서울특별시", "city": "용산구", "district": "서계동" }
{ "index": { "_id": 170 } }
{ "province": "서울특별시", "city": "용산구", "district": "청파동1가" }
{ "index": { "_id": 171 } }
{ "province": "서울특별시", "city": "용산구", "district": "청파동2가" }
{ "index": { "_id": 172 } }
{ "province": "서울특별시", "city": "용산구", "district": "청파동3가" }
{ "index": { "_id": 173 } }
{ "province": "서울특별시", "city": "용산구", "district": "원효로1가" }
{ "index": { "_id": 174 } }
{ "province": "서울특별시", "city": "용산구", "district": "원효로2가" }
{ "index": { "_id": 175 } }
{ "province": "서울특별시", "city": "용산구", "district": "신창동" }
{ "index": { "_id": 176 } }
{ "province": "서울특별시", "city": "용산구", "district": "산천동" }
{ "index": { "_id": 177 } }
{ "province": "서울특별시", "city": "용산구", "district": "청암동" }
{ "index": { "_id": 178 } }
{ "province": "서울특별시", "city": "용산구", "district": "원효로3가" }
{ "index": { "_id": 179 } }
{ "province": "서울특별시", "city": "용산구", "district": "원효로4가" }
{ "index": { "_id": 180 } }
{ "province": "서울특별시", "city": "용산구", "district": "효창동" }
{ "index": { "_id": 181 } }
{ "province": "서울특별시", "city": "용산구", "district": "도원동" }
{ "index": { "_id": 182 } }
{ "province": "서울특별시", "city": "용산구", "district": "용문동" }
{ "index": { "_id": 183 } }
{ "province": "서울특별시", "city": "용산구", "district": "문배동" }
{ "index": { "_id": 184 } }
{ "province": "서울특별시", "city": "용산구", "district": "신계동" }
{ "index": { "_id": 185 } }
{ "province": "서울특별시", "city": "용산구", "district": "한강로1가" }
{ "index": { "_id": 186 } }
{ "province": "서울특별시", "city": "용산구", "district": "한강로2가" }
{ "index": { "_id": 187 } }
{ "province": "서울특별시", "city": "용산구", "district": "용산동3가" }
{ "index": { "_id": 188 } }
{ "province": "서울특별시", "city": "용산구", "district": "용산동5가" }
{ "index": { "_id": 189 } }
{ "province": "서울특별시", "city": "용산구", "district": "한강로3가" }
{ "index": { "_id": 190 } }
{ "province": "서울특별시", "city": "용산구", "district": "이촌동" }
{ "index": { "_id": 191 } }
{ "province": "서울특별시", "city": "용산구", "district": "이태원동" }
{ "index": { "_id": 192 } }
{ "province": "서울특별시", "city": "용산구", "district": "한남동" }
{ "index": { "_id": 193 } }
{ "province": "서울특별시", "city": "용산구", "district": "동빙고동" }
{ "index": { "_id": 194 } }
{ "province": "서울특별시", "city": "용산구", "district": "서빙고동" }
{ "index": { "_id": 195 } }
{ "province": "서울특별시", "city": "용산구", "district": "주성동" }
{ "index": { "_id": 196 } }
{ "province": "서울특별시", "city": "용산구", "district": "용산동6가" }
{ "index": { "_id": 197 } }
{ "province": "서울특별시", "city": "용산구", "district": "보광동" }
{ "index": { "_id": 198 } }
{ "province": "서울특별시", "city": "성동구", "district": "상왕십리동" }
{ "index": { "_id": 199 } }
{ "province": "서울특별시", "city": "성동구", "district": "하왕십리동" }
{ "index": { "_id": 200 } }
{ "province": "서울특별시", "city": "성동구", "district": "홍익동" }
{ "index": { "_id": 201 } }
{ "province": "서울특별시", "city": "성동구", "district": "도선동" }
{ "index": { "_id": 202 } }
{ "province": "서울특별시", "city": "성동구", "district": "마장동" }
{ "index": { "_id": 203 } }
{ "province": "서울특별시", "city": "성동구", "district": "사근동" }
{ "index": { "_id": 204 } }
{ "province": "서울특별시", "city": "성동구", "district": "행당동" }
{ "index": { "_id": 205 } }
{ "province": "서울특별시", "city": "성동구", "district": "응봉동" }
{ "index": { "_id": 206 } }
{ "province": "서울특별시", "city": "성동구", "district": "금호동1가" }
{ "index": { "_id": 207 } }
{ "province": "서울특별시", "city": "성동구", "district": "금호동2가" }
{ "index": { "_id": 208 } }
{ "province": "서울특별시", "city": "성동구", "district": "금호동3가" }
{ "index": { "_id": 209 } }
{ "province": "서울특별시", "city": "성동구", "district": "금호동4가" }
{ "index": { "_id": 210 } }
{ "province": "서울특별시", "city": "성동구", "district": "옥수동" }
{ "index": { "_id": 211 } }
{ "province": "서울특별시", "city": "성동구", "district": "성수동1가" }
{ "index": { "_id": 212 } }
{ "province": "서울특별시", "city": "성동구", "district": "성수동2가" }
{ "index": { "_id": 213 } }
{ "province": "서울특별시", "city": "성동구", "district": "송정동" }
{ "index": { "_id": 214 } }
{ "province": "서울특별시", "city": "성동구", "district": "용답동" }
{ "index": { "_id": 215 } }
{ "province": "서울특별시", "city": "광진구", "district": "중곡동" }
{ "index": { "_id": 216 } }
{ "province": "서울특별시", "city": "광진구", "district": "능동" }
{ "index": { "_id": 217 } }
{ "province": "서울특별시", "city": "광진구", "district": "구의동" }
{ "index": { "_id": 218 } }
{ "province": "서울특별시", "city": "광진구", "district": "광장동" }
{ "index": { "_id": 219 } }
{ "province": "서울특별시", "city": "광진구", "district": "자양동" }
{ "index": { "_id": 220 } }
{ "province": "서울특별시", "city": "광진구", "district": "화양동" }
{ "index": { "_id": 221 } }
{ "province": "서울특별시", "city": "광진구", "district": "군자동" }
{ "index": { "_id": 222 } }
{ "province": "서울특별시", "city": "동대문구", "district": "신설동" }
{ "index": { "_id": 223 } }
{ "province": "서울특별시", "city": "동대문구", "district": "용두동" }
{ "index": { "_id": 224 } }
{ "province": "서울특별시", "city": "동대문구", "district": "제기동" }
{ "index": { "_id": 225 } }
{ "province": "서울특별시", "city": "동대문구", "district": "전농동" }
{ "index": { "_id": 226 } }
{ "province": "서울특별시", "city": "동대문구", "district": "답십리동" }
{ "index": { "_id": 227 } }
{ "province": "서울특별시", "city": "동대문구", "district": "장안동" }
{ "index": { "_id": 228 } }
{ "province": "서울특별시", "city": "동대문구", "district": "청량리동" }
{ "index": { "_id": 229 } }
{ "province": "서울특별시", "city": "동대문구", "district": "회기동" }
{ "index": { "_id": 230 } }
{ "province": "서울특별시", "city": "동대문구", "district": "휘경동" }
{ "index": { "_id": 231 } }
{ "province": "서울특별시", "city": "동대문구", "district": "이문동" }
{ "index": { "_id": 232 } }
{ "province": "서울특별시", "city": "중랑구", "district": "면목동" }
{ "index": { "_id": 233 } }
{ "province": "서울특별시", "city": "중랑구", "district": "상봉동" }
{ "index": { "_id": 234 } }
{ "province": "서울특별시", "city": "중랑구", "district": "중화동" }
{ "index": { "_id": 235 } }
{ "province": "서울특별시", "city": "중랑구", "district": "묵동" }
{ "index": { "_id": 236 } }
{ "province": "서울특별시", "city": "중랑구", "district": "망우동" }
{ "index": { "_id": 237 } }
{ "province": "서울특별시", "city": "중랑구", "district": "신내동" }
{ "index": { "_id": 238 } }
{ "province": "서울특별시", "city": "성북구", "district": "성북동" }
{ "index": { "_id": 239 } }
{ "province": "서울특별시", "city": "성북구", "district": "성북동1가" }
{ "index": { "_id": 240 } }
{ "province": "서울특별시", "city": "성북구", "district": "돈암동" }
{ "index": { "_id": 241 } }
{ "province": "서울특별시", "city": "성북구", "district": "동소문동1가" }
{ "index": { "_id": 242 } }
{ "province": "서울특별시", "city": "성북구", "district": "동소문동2가" }
{ "index": { "_id": 243 } }
{ "province": "서울특별시", "city": "성북구", "district": "동소문동3가" }
{ "index": { "_id": 244 } }
{ "province": "서울특별시", "city": "성북구", "district": "동소문동4가" }
{ "index": { "_id": 245 } }
{ "province": "서울특별시", "city": "성북구", "district": "동소문동5가" }
{ "index": { "_id": 246 } }
{ "province": "서울특별시", "city": "성북구", "district": "동소문동6가" }
{ "index": { "_id": 247 } }
{ "province": "서울특별시", "city": "성북구", "district": "동소문동7가" }
{ "index": { "_id": 248 } }
{ "province": "서울특별시", "city": "성북구", "district": "삼선동1가" }
{ "index": { "_id": 249 } }
{ "province": "서울특별시", "city": "성북구", "district": "삼선동2가" }
{ "index": { "_id": 250 } }
{ "province": "서울특별시", "city": "성북구", "district": "삼선동3가" }
{ "index": { "_id": 251 } }
{ "province": "서울특별시", "city": "성북구", "district": "삼선동4가" }
{ "index": { "_id": 252 } }
{ "province": "서울특별시", "city": "성북구", "district": "삼선동5가" }
{ "index": { "_id": 253 } }
{ "province": "서울특별시", "city": "성북구", "district": "동선동1가" }
{ "index": { "_id": 254 } }
{ "province": "서울특별시", "city": "성북구", "district": "동선동2가" }
{ "index": { "_id": 255 } }
{ "province": "서울특별시", "city": "성북구", "district": "동선동3가" }
{ "index": { "_id": 256 } }
{ "province": "서울특별시", "city": "성북구", "district": "동선동4가" }
{ "index": { "_id": 257 } }
{ "province": "서울특별시", "city": "성북구", "district": "동선동5가" }
{ "index": { "_id": 258 } }
{ "province": "서울특별시", "city": "성북구", "district": "안암동1가" }
{ "index": { "_id": 259 } }
{ "province": "서울특별시", "city": "성북구", "district": "안암동2가" }
{ "index": { "_id": 260 } }
{ "province": "서울특별시", "city": "성북구", "district": "안암동3가" }
{ "index": { "_id": 261 } }
{ "province": "서울특별시", "city": "성북구", "district": "안암동4가" }
{ "index": { "_id": 262 } }
{ "province": "서울특별시", "city": "성북구", "district": "안암동5가" }
{ "index": { "_id": 263 } }
{ "province": "서울특별시", "city": "성북구", "district": "보문동4가" }
{ "index": { "_id": 264 } }
{ "province": "서울특별시", "city": "성북구", "district": "보문동5가" }
{ "index": { "_id": 265 } }
{ "province": "서울특별시", "city": "성북구", "district": "보문동6가" }
{ "index": { "_id": 266 } }
{ "province": "서울특별시", "city": "성북구", "district": "보문동7가" }
{ "index": { "_id": 267 } }
{ "province": "서울특별시", "city": "성북구", "district": "보문동1가" }
{ "index": { "_id": 268 } }
{ "province": "서울특별시", "city": "성북구", "district": "보문동2가" }
{ "index": { "_id": 269 } }
{ "province": "서울특별시", "city": "성북구", "district": "보문동3가" }
{ "index": { "_id": 270 } }
{ "province": "서울특별시", "city": "성북구", "district": "정릉동" }
{ "index": { "_id": 271 } }
{ "province": "서울특별시", "city": "성북구", "district": "길음동" }
{ "index": { "_id": 272 } }
{ "province": "서울특별시", "city": "성북구", "district": "종암동" }
{ "index": { "_id": 273 } }
{ "province": "서울특별시", "city": "성북구", "district": "하월곡동" }
{ "index": { "_id": 274 } }
{ "province": "서울특별시", "city": "성북구", "district": "상월곡동" }
{ "index": { "_id": 275 } }
{ "province": "서울특별시", "city": "성북구", "district": "장위동" }
{ "index": { "_id": 276 } }
{ "province": "서울특별시", "city": "성북구", "district": "석관동" }
{ "index": { "_id": 277 } }
{ "province": "서울특별시", "city": "강북구", "district": "미아동" }
{ "index": { "_id": 278 } }
{ "province": "서울특별시", "city": "강북구", "district": "번동" }
{ "index": { "_id": 279 } }
{ "province": "서울특별시", "city": "강북구", "district": "수유동" }
{ "index": { "_id": 280 } }
{ "province": "서울특별시", "city": "강북구", "district": "우이동" }
{ "index": { "_id": 281 } }
{ "province": "서울특별시", "city": "도봉구", "district": "쌍문동" }
{ "index": { "_id": 282 } }
{ "province": "서울특별시", "city": "도봉구", "district": "방학동" }
{ "index": { "_id": 283 } }
{ "province": "서울특별시", "city": "도봉구", "district": "창동" }
{ "index": { "_id": 284 } }
{ "province": "서울특별시", "city": "도봉구", "district": "도봉동" }
{ "index": { "_id": 285 } }
{ "province": "서울특별시", "city": "노원구", "district": "월계동" }
{ "index": { "_id": 286 } }
{ "province": "서울특별시", "city": "노원구", "district": "공릉동" }
{ "index": { "_id": 287 } }
{ "province": "서울특별시", "city": "노원구", "district": "하계동" }
{ "index": { "_id": 288 } }
{ "province": "서울특별시", "city": "노원구", "district": "상계동" }
{ "index": { "_id": 289 } }
{ "province": "서울특별시", "city": "노원구", "district": "중계동" }
{ "index": { "_id": 290 } }
{ "province": "서울특별시", "city": "은평구", "district": "수색동" }
{ "index": { "_id": 291 } }
{ "province": "서울특별시", "city": "은평구", "district": "녹번동" }
{ "index": { "_id": 292 } }
{ "province": "서울특별시", "city": "은평구", "district": "불광동" }
{ "index": { "_id": 293 } }
{ "province": "서울특별시", "city": "은평구", "district": "갈현동" }
{ "index": { "_id": 294 } }
{ "province": "서울특별시", "city": "은평구", "district": "구산동" }
{ "index": { "_id": 295 } }
{ "province": "서울특별시", "city": "은평구", "district": "대조동" }
{ "index": { "_id": 296 } }
{ "province": "서울특별시", "city": "은평구", "district": "응암동" }
{ "index": { "_id": 297 } }
{ "province": "서울특별시", "city": "은평구", "district": "역촌동" }
{ "index": { "_id": 298 } }
{ "province": "서울특별시", "city": "은평구", "district": "신사동" }
{ "index": { "_id": 299 } }
{ "province": "서울특별시", "city": "은평구", "district": "증산동" }
{ "index": { "_id": 300 } }
{ "province": "서울특별시", "city": "은평구", "district": "진관동" }
{ "index": { "_id": 301 } }
{ "province": "서울특별시", "city": "서대문구", "district": "충정로2가" }
{ "index": { "_id": 302 } }
{ "province": "서울특별시", "city": "서대문구", "district": "충정로3가" }
{ "index": { "_id": 303 } }
{ "province": "서울특별시", "city": "서대문구", "district": "합동" }
{ "index": { "_id": 304 } }
{ "province": "서울특별시", "city": "서대문구", "district": "미근동" }
{ "index": { "_id": 305 } }
{ "province": "서울특별시", "city": "서대문구", "district": "냉천동" }
{ "index": { "_id": 306 } }
{ "province": "서울특별시", "city": "서대문구", "district": "천연동" }
{ "index": { "_id": 307 } }
{ "province": "서울특별시", "city": "서대문구", "district": "옥천동" }
{ "index": { "_id": 308 } }
{ "province": "서울특별시", "city": "서대문구", "district": "영천동" }
{ "index": { "_id": 309 } }
{ "province": "서울특별시", "city": "서대문구", "district": "현저동" }
{ "index": { "_id": 310 } }
{ "province": "서울특별시", "city": "서대문구", "district": "북아현동" }
{ "index": { "_id": 311 } }
{ "province": "서울특별시", "city": "서대문구", "district": "홍제동" }
{ "index": { "_id": 312 } }
{ "province": "서울특별시", "city": "서대문구", "district": "대현동" }
{ "index": { "_id": 313 } }
{ "province": "서울특별시", "city": "서대문구", "district": "대신동" }
{ "index": { "_id": 314 } }
{ "province": "서울특별시", "city": "서대문구", "district": "신촌동" }
{ "index": { "_id": 315 } }
{ "province": "서울특별시", "city": "서대문구", "district": "봉원동" }
{ "index": { "_id": 316 } }
{ "province": "서울특별시", "city": "서대문구", "district": "창천동" }
{ "index": { "_id": 317 } }
{ "province": "서울특별시", "city": "서대문구", "district": "연희동" }
{ "index": { "_id": 318 } }
{ "province": "서울특별시", "city": "서대문구", "district": "홍은동" }
{ "index": { "_id": 319 } }
{ "province": "서울특별시", "city": "서대문구", "district": "북가좌동" }
{ "index": { "_id": 320 } }
{ "province": "서울특별시", "city": "서대문구", "district": "남가좌동" }
{ "index": { "_id": 321 } }
{ "province": "서울특별시", "city": "마포구", "district": "아현동" }
{ "index": { "_id": 322 } }
{ "province": "서울특별시", "city": "마포구", "district": "공덕동" }
{ "index": { "_id": 323 } }
{ "province": "서울특별시", "city": "마포구", "district": "신공덕동" }
{ "index": { "_id": 324 } }
{ "province": "서울특별시", "city": "마포구", "district": "도화동" }
{ "index": { "_id": 325 } }
{ "province": "서울특별시", "city": "마포구", "district": "용강동" }
{ "index": { "_id": 326 } }
{ "province": "서울특별시", "city": "마포구", "district": "토정동" }
{ "index": { "_id": 327 } }
{ "province": "서울특별시", "city": "마포구", "district": "마포동" }
{ "index": { "_id": 328 } }
{ "province": "서울특별시", "city": "마포구", "district": "대흥동" }
{ "index": { "_id": 329 } }
{ "province": "서울특별시", "city": "마포구", "district": "염리동" }
{ "index": { "_id": 330 } }
{ "province": "서울특별시", "city": "마포구", "district": "노고산동" }
{ "index": { "_id": 331 } }
{ "province": "서울특별시", "city": "마포구", "district": "신수동" }
{ "index": { "_id": 332 } }
{ "province": "서울특별시", "city": "마포구", "district": "현석동" }
{ "index": { "_id": 333 } }
{ "province": "서울특별시", "city": "마포구", "district": "구수동" }
{ "index": { "_id": 334 } }
{ "province": "서울특별시", "city": "마포구", "district": "창전동" }
{ "index": { "_id": 335 } }
{ "province": "서울특별시", "city": "마포구", "district": "상수동" }
{ "index": { "_id": 336 } }
{ "province": "서울특별시", "city": "마포구", "district": "하중동" }
{ "index": { "_id": 337 } }
{ "province": "서울특별시", "city": "마포구", "district": "신정동" }
{ "index": { "_id": 338 } }
{ "province": "서울특별시", "city": "마포구", "district": "당인동" }
{ "index": { "_id": 339 } }
{ "province": "서울특별시", "city": "마포구", "district": "서교동" }
{ "index": { "_id": 340 } }
{ "province": "서울특별시", "city": "마포구", "district": "동교동" }
{ "index": { "_id": 341 } }
{ "province": "서울특별시", "city": "마포구", "district": "합정동" }
{ "index": { "_id": 342 } }
{ "province": "서울특별시", "city": "마포구", "district": "망원동" }
{ "index": { "_id": 343 } }
{ "province": "서울특별시", "city": "마포구", "district": "연남동" }
{ "index": { "_id": 344 } }
{ "province": "서울특별시", "city": "마포구", "district": "성산동" }
{ "index": { "_id": 345 } }
{ "province": "서울특별시", "city": "마포구", "district": "중동" }
{ "index": { "_id": 346 } }
{ "province": "서울특별시", "city": "마포구", "district": "상암동" }
{ "index": { "_id": 347 } }
{ "province": "서울특별시", "city": "양천구", "district": "신정동" }
{ "index": { "_id": 348 } }
{ "province": "서울특별시", "city": "양천구", "district": "목동" }
{ "index": { "_id": 349 } }
{ "province": "서울특별시", "city": "양천구", "district": "신월동" }
{ "index": { "_id": 350 } }
{ "province": "서울특별시", "city": "강서구", "district": "염창동" }
{ "index": { "_id": 351 } }
{ "province": "서울특별시", "city": "강서구", "district": "등촌동" }
{ "index": { "_id": 352 } }
{ "province": "서울특별시", "city": "강서구", "district": "화곡동" }
{ "index": { "_id": 353 } }
{ "province": "서울특별시", "city": "강서구", "district": "가양동" }
{ "index": { "_id": 354 } }
{ "province": "서울특별시", "city": "강서구", "district": "마곡동" }
{ "index": { "_id": 355 } }
{ "province": "서울특별시", "city": "강서구", "district": "내발산동" }
{ "index": { "_id": 356 } }
{ "province": "서울특별시", "city": "강서구", "district": "외발산동" }
{ "index": { "_id": 357 } }
{ "province": "서울특별시", "city": "강서구", "district": "공항동" }
{ "index": { "_id": 358 } }
{ "province": "서울특별시", "city": "강서구", "district": "방화동" }
{ "index": { "_id": 359 } }
{ "province": "서울특별시", "city": "강서구", "district": "개화동" }
{ "index": { "_id": 360 } }
{ "province": "서울특별시", "city": "강서구", "district": "과해동" }
{ "index": { "_id": 361 } }
{ "province": "서울특별시", "city": "강서구", "district": "오곡동" }
{ "index": { "_id": 362 } }
{ "province": "서울특별시", "city": "강서구", "district": "오쇠동" }
{ "index": { "_id": 363 } }
{ "province": "서울특별시", "city": "구로구", "district": "신도림동" }
{ "index": { "_id": 364 } }
{ "province": "서울특별시", "city": "구로구", "district": "구로동" }
{ "index": { "_id": 365 } }
{ "province": "서울특별시", "city": "구로구", "district": "가리봉동" }
{ "index": { "_id": 366 } }
{ "province": "서울특별시", "city": "구로구", "district": "고척동" }
{ "index": { "_id": 367 } }
{ "province": "서울특별시", "city": "구로구", "district": "개봉동" }
{ "index": { "_id": 368 } }
{ "province": "서울특별시", "city": "구로구", "district": "오류동" }
{ "index": { "_id": 369 } }
{ "province": "서울특별시", "city": "구로구", "district": "궁동" }
{ "index": { "_id": 370 } }
{ "province": "서울특별시", "city": "구로구", "district": "온수동" }
{ "index": { "_id": 371 } }
{ "province": "서울특별시", "city": "구로구", "district": "천왕동" }
{ "index": { "_id": 372 } }
{ "province": "서울특별시", "city": "구로구", "district": "항동" }
{ "index": { "_id": 373 } }
{ "province": "서울특별시", "city": "금천구", "district": "가산동" }
{ "index": { "_id": 374 } }
{ "province": "서울특별시", "city": "금천구", "district": "독산동" }
{ "index": { "_id": 375 } }
{ "province": "서울특별시", "city": "금천구", "district": "시흥동" }
{ "index": { "_id": 376 } }
{ "province": "서울특별시", "city": "영등포구", "district": "영등포동" }
{ "index": { "_id": 377 } }
{ "province": "서울특별시", "city": "영등포구", "district": "영등포동1가" }
{ "index": { "_id": 378 } }
{ "province": "서울특별시", "city": "영등포구", "district": "영등포동2가" }
{ "index": { "_id": 379 } }
{ "province": "서울특별시", "city": "영등포구", "district": "영등포동3가" }
{ "index": { "_id": 380 } }
{ "province": "서울특별시", "city": "영등포구", "district": "영등포동4가" }
{ "index": { "_id": 381 } }
{ "province": "서울특별시", "city": "영등포구", "district": "영등포동5가" }
{ "index": { "_id": 382 } }
{ "province": "서울특별시", "city": "영등포구", "district": "영등포동6가" }
{ "index": { "_id": 383 } }
{ "province": "서울특별시", "city": "영등포구", "district": "영등포동7가" }
{ "index": { "_id": 384 } }
{ "province": "서울특별시", "city": "영등포구", "district": "영등포동8가" }
{ "index": { "_id": 385 } }
{ "province": "서울특별시", "city": "영등포구", "district": "여의도동" }
{ "index": { "_id": 386 } }
{ "province": "서울특별시", "city": "영등포구", "district": "당산동1가" }
{ "index": { "_id": 387 } }
{ "province": "서울특별시", "city": "영등포구", "district": "당산동2가" }
{ "index": { "_id": 388 } }
{ "province": "서울특별시", "city": "영등포구", "district": "당산동3가" }
{ "index": { "_id": 389 } }
{ "province": "서울특별시", "city": "영등포구", "district": "당산동4가" }
{ "index": { "_id": 390 } }
{ "province": "서울특별시", "city": "영등포구", "district": "당산동5가" }
{ "index": { "_id": 391 } }
{ "province": "서울특별시", "city": "영등포구", "district": "당산동6가" }
{ "index": { "_id": 392 } }
{ "province": "서울특별시", "city": "영등포구", "district": "당산동" }
{ "index": { "_id": 393 } }
{ "province": "서울특별시", "city": "영등포구", "district": "도림동" }
{ "index": { "_id": 394 } }
{ "province": "서울특별시", "city": "영등포구", "district": "문래동1가" }
{ "index": { "_id": 395 } }
{ "province": "서울특별시", "city": "영등포구", "district": "문래동2가" }
{ "index": { "_id": 396 } }
{ "province": "서울특별시", "city": "영등포구", "district": "문래동3가" }
{ "index": { "_id": 397 } }
{ "province": "서울특별시", "city": "영등포구", "district": "문래동4가" }
{ "index": { "_id": 398 } }
{ "province": "서울특별시", "city": "영등포구", "district": "문래동5가" }
{ "index": { "_id": 399 } }
{ "province": "서울특별시", "city": "영등포구", "district": "문래동6가" }
{ "index": { "_id": 400 } }
{ "province": "서울특별시", "city": "영등포구", "district": "양평동1가" }
{ "index": { "_id": 401 } }
{ "province": "서울특별시", "city": "영등포구", "district": "양평동2가" }
{ "index": { "_id": 402 } }
{ "province": "서울특별시", "city": "영등포구", "district": "양평동3가" }
{ "index": { "_id": 403 } }
{ "province": "서울특별시", "city": "영등포구", "district": "양평동4가" }
{ "index": { "_id": 404 } }
{ "province": "서울특별시", "city": "영등포구", "district": "양평동5가" }
{ "index": { "_id": 405 } }
{ "province": "서울특별시", "city": "영등포구", "district": "양평동6가" }
{ "index": { "_id": 406 } }
{ "province": "서울특별시", "city": "영등포구", "district": "양화동" }
{ "index": { "_id": 407 } }
{ "province": "서울특별시", "city": "영등포구", "district": "신길동" }
{ "index": { "_id": 408 } }
{ "province": "서울특별시", "city": "영등포구", "district": "대림동" }
{ "index": { "_id": 409 } }
{ "province": "서울특별시", "city": "영등포구", "district": "양평동" }
{ "index": { "_id": 410 } }
{ "province": "서울특별시", "city": "동작구", "district": "노량진동" }
{ "index": { "_id": 411 } }
{ "province": "서울특별시", "city": "동작구", "district": "상도동" }
{ "index": { "_id": 412 } }
{ "province": "서울특별시", "city": "동작구", "district": "상도1동" }
{ "index": { "_id": 413 } }
{ "province": "서울특별시", "city": "동작구", "district": "본동" }
{ "index": { "_id": 414 } }
{ "province": "서울특별시", "city": "동작구", "district": "흑석동" }
{ "index": { "_id": 415 } }
{ "province": "서울특별시", "city": "동작구", "district": "동작동" }
{ "index": { "_id": 416 } }
{ "province": "서울특별시", "city": "동작구", "district": "사당동" }
{ "index": { "_id": 417 } }
{ "province": "서울특별시", "city": "동작구", "district": "대방동" }
{ "index": { "_id": 418 } }
{ "province": "서울특별시", "city": "동작구", "district": "신대방동" }
{ "index": { "_id": 419 } }
{ "province": "서울특별시", "city": "관악구", "district": "봉천동" }
{ "index": { "_id": 420 } }
{ "province": "서울특별시", "city": "관악구", "district": "신림동" }
{ "index": { "_id": 421 } }
{ "province": "서울특별시", "city": "관악구", "district": "남현동" }
{ "index": { "_id": 422 } }
{ "province": "서울특별시", "city": "서초구", "district": "방배동" }
{ "index": { "_id": 423 } }
{ "province": "서울특별시", "city": "서초구", "district": "양재동" }
{ "index": { "_id": 424 } }
{ "province": "서울특별시", "city": "서초구", "district": "우면동" }
{ "index": { "_id": 425 } }
{ "province": "서울특별시", "city": "서초구", "district": "원지동" }
{ "index": { "_id": 426 } }
{ "province": "서울특별시", "city": "서초구", "district": "잠원동" }
{ "index": { "_id": 427 } }
{ "province": "서울특별시", "city": "서초구", "district": "반포동" }
{ "index": { "_id": 428 } }
{ "province": "서울특별시", "city": "서초구", "district": "서초동" }
{ "index": { "_id": 429 } }
{ "province": "서울특별시", "city": "서초구", "district": "내곡동" }
{ "index": { "_id": 430 } }
{ "province": "서울특별시", "city": "서초구", "district": "염곡동" }
{ "index": { "_id": 431 } }
{ "province": "서울특별시", "city": "서초구", "district": "신원동" }
{ "index": { "_id": 432 } }
{ "province": "서울특별시", "city": "강남구", "district": "역삼동" }
{ "index": { "_id": 433 } }
{ "province": "서울특별시", "city": "강남구", "district": "개포동" }
{ "index": { "_id": 434 } }
{ "province": "서울특별시", "city": "강남구", "district": "청담동" }
{ "index": { "_id": 435 } }
{ "province": "서울특별시", "city": "강남구", "district": "삼성동" }
{ "index": { "_id": 436 } }
{ "province": "서울특별시", "city": "강남구", "district": "대치동" }
{ "index": { "_id": 437 } }
{ "province": "서울특별시", "city": "강남구", "district": "신사동" }
{ "index": { "_id": 438 } }
{ "province": "서울특별시", "city": "강남구", "district": "논현동" }
{ "index": { "_id": 439 } }
{ "province": "서울특별시", "city": "강남구", "district": "압구정동" }
{ "index": { "_id": 440 } }
{ "province": "서울특별시", "city": "강남구", "district": "세곡동" }
{ "index": { "_id": 441 } }
{ "province": "서울특별시", "city": "강남구", "district": "자곡동" }
{ "index": { "_id": 442 } }
{ "province": "서울특별시", "city": "강남구", "district": "율현동" }
{ "index": { "_id": 443 } }
{ "province": "서울특별시", "city": "강남구", "district": "일원동" }
{ "index": { "_id": 444 } }
{ "province": "서울특별시", "city": "강남구", "district": "수서동" }
{ "index": { "_id": 445 } }
{ "province": "서울특별시", "city": "강남구", "district": "도곡동" }
{ "index": { "_id": 446 } }
{ "province": "서울특별시", "city": "송파구", "district": "잠실동" }
{ "index": { "_id": 447 } }
{ "province": "서울특별시", "city": "송파구", "district": "신천동" }
{ "index": { "_id": 448 } }
{ "province": "서울특별시", "city": "송파구", "district": "풍납동" }
{ "index": { "_id": 449 } }
{ "province": "서울특별시", "city": "송파구", "district": "송파동" }
{ "index": { "_id": 450 } }
{ "province": "서울특별시", "city": "송파구", "district": "석촌동" }
{ "index": { "_id": 451 } }
{ "province": "서울특별시", "city": "송파구", "district": "삼전동" }
{ "index": { "_id": 452 } }
{ "province": "서울특별시", "city": "송파구", "district": "가락동" }
{ "index": { "_id": 453 } }
{ "province": "서울특별시", "city": "송파구", "district": "문정동" }
{ "index": { "_id": 454 } }
{ "province": "서울특별시", "city": "송파구", "district": "장지동" }
{ "index": { "_id": 455 } }
{ "province": "서울특별시", "city": "송파구", "district": "방이동" }
{ "index": { "_id": 456 } }
{ "province": "서울특별시", "city": "송파구", "district": "오금동" }
{ "index": { "_id": 457 } }
{ "province": "서울특별시", "city": "송파구", "district": "거여동" }
{ "index": { "_id": 458 } }
{ "province": "서울특별시", "city": "송파구", "district": "마천동" }
{ "index": { "_id": 459 } }
{ "province": "서울특별시", "city": "강동구", "district": "명일동" }
{ "index": { "_id": 460 } }
{ "province": "서울특별시", "city": "강동구", "district": "고덕동" }
{ "index": { "_id": 461 } }
{ "province": "서울특별시", "city": "강동구", "district": "상일동" }
{ "index": { "_id": 462 } }
{ "province": "서울특별시", "city": "강동구", "district": "길동" }
{ "index": { "_id": 463 } }
{ "province": "서울특별시", "city": "강동구", "district": "둔촌동" }
{ "index": { "_id": 464 } }
{ "province": "서울특별시", "city": "강동구", "district": "암사동" }
{ "index": { "_id": 465 } }
{ "province": "서울특별시", "city": "강동구", "district": "성내동" }
{ "index": { "_id": 466 } }
{ "province": "서울특별시", "city": "강동구", "district": "천호동" }
{ "index": { "_id": 467 } }
{ "province": "서울특별시", "city": "강동구", "district": "강일동" }
'

echo ""
echo "[INFO] Region data inserted into Elasticsearch"
