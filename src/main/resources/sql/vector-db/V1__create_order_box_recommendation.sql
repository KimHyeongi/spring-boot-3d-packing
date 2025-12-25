-- =====================================================
-- order_box_recommendation 테이블 DDL
-- 주문-박스 추천 벡터 문서 메타데이터 저장용
-- 대상 DB: vector-db (PgVector)
-- =====================================================

CREATE TABLE IF NOT EXISTS order_box_recommendation
(
    document_id          VARCHAR(36)   NOT NULL,
    sku_codes_hash       VARCHAR(64)   NOT NULL,
    sku_codes            VARCHAR(2000) NOT NULL,
    sku_quantities       JSONB,
    total_item_count     INTEGER       NOT NULL,
    total_cbm            BIGINT        NOT NULL,
    recommended_box_code VARCHAR(45)   NOT NULL,
    recommended_box_name VARCHAR(100)  NOT NULL,
    recommended_box_size VARCHAR(50),
    embedding_content    TEXT          NOT NULL,
    created_at           TIMESTAMP     NOT NULL,
    last_hit_at          TIMESTAMP,
    hit_count            INTEGER       NOT NULL DEFAULT 0,

    CONSTRAINT pk_order_box_recommendation PRIMARY KEY (document_id)
);

-- 인덱스
CREATE INDEX IF NOT EXISTS idx_order_box_rec_01 ON order_box_recommendation (sku_codes_hash);
CREATE INDEX IF NOT EXISTS idx_order_box_rec_02 ON order_box_recommendation (recommended_box_code);
CREATE INDEX IF NOT EXISTS idx_order_box_rec_03 ON order_box_recommendation (created_at);

-- 코멘트
COMMENT ON TABLE order_box_recommendation IS '주문-박스 추천 벡터 문서 메타데이터';
COMMENT ON COLUMN order_box_recommendation.document_id IS '문서 ID (UUID, vector_store.id와 동일)';
COMMENT ON COLUMN order_box_recommendation.sku_codes_hash IS 'SKU코드:수량 조합 SHA-256 해시 (정확 매칭용)';
COMMENT ON COLUMN order_box_recommendation.sku_codes IS 'SKU 코드 목록 (정렬됨, 콤마 구분)';
COMMENT ON COLUMN order_box_recommendation.sku_quantities IS 'SKU별 수량 JSON (예: {"SKU001": 2, "SKU002": 3})';
COMMENT ON COLUMN order_box_recommendation.total_item_count IS '총 상품 수';
COMMENT ON COLUMN order_box_recommendation.total_cbm IS '총 CBM';
COMMENT ON COLUMN order_box_recommendation.recommended_box_code IS '추천 박스 코드';
COMMENT ON COLUMN order_box_recommendation.recommended_box_name IS '추천 박스 이름';
COMMENT ON COLUMN order_box_recommendation.recommended_box_size IS '추천 박스 크기 (예: 384x284x234mm)';
COMMENT ON COLUMN order_box_recommendation.embedding_content IS '임베딩용 원본 텍스트';
COMMENT ON COLUMN order_box_recommendation.created_at IS '생성일시';
COMMENT ON COLUMN order_box_recommendation.last_hit_at IS '마지막 캐시 히트 일시';
COMMENT ON COLUMN order_box_recommendation.hit_count IS '캐시 히트 카운트';
