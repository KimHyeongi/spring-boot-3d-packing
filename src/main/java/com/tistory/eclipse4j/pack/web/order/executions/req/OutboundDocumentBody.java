package com.tistory.eclipse4j.pack.web.order.executions.req;

import java.util.List;

public record OutboundDocumentBody(
        String shpoky,
        List<SkuItem> items
) {

    public record SkuItem(
            String skuCode,
            int quantity
    ) {
    }
}
