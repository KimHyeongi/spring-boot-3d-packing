-- =====================================================
-- V2: 시각화를 위한 배치 정보 컬럼 추가
-- 대상 DB: vector-db (PgVector)
-- =====================================================

-- 박스 내부 크기 정보 (JSON)
ALTER TABLE order_box_recommendation
    ADD COLUMN IF NOT EXISTS box_dimension JSONB;

-- 아이템 배치 정보 (JSON Array)
ALTER TABLE order_box_recommendation
    ADD COLUMN IF NOT EXISTS placements JSONB;

-- 코멘트
COMMENT ON COLUMN order_box_recommendation.box_dimension IS '박스 내부 크기 (예: {"width": 334, "length": 239, "height": 198})';
COMMENT ON COLUMN order_box_recommendation.placements IS '아이템 배치 정보 배열 (예: [{"skuCode": "SKU001", "x": 0, "y": 0, "z": 0, ...}])';
