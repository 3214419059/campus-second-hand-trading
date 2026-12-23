<template>
    <div class="footer">
        <div class="footer-content">
            <div class="footer-left">
                <span class="footer-brand">校园二手交易平台</span>
                <span class="footer-dot">·</span>
                <span class="footer-tagline">本校师生实名认证 · 校内当面自提 · 信用分护航</span>
            </div>
            <div class="footer-right">让每一件闲置在校园继续发光</div>
        </div>
    </div>
</template>

<script>
    export default {
        name: "app-foot"
    }
</script>

<style scoped>
    .footer {
        margin-top: 40px;
        padding: 20px 4px 8px;
        width: 100%;
        border-top: 1px solid var(--campus-border, #e5e8e4);
        color: var(--campus-text-muted, #86918b);
    }

    .footer-content {
        display: flex;
        align-items: center;
        justify-content: space-between;
        flex-wrap: wrap;
        gap: 8px;
        font-size: 13px;
    }

    .footer-left {
        display: flex;
        align-items: center;
        flex-wrap: wrap;
        gap: 6px;
    }

    .footer-brand {
        color: var(--campus-text-secondary, #525e58);
        font-weight: 600;
    }

    .footer-dot {
        color: #c2cbc5;
    }

    .footer-right {
        color: #96a09a;
        font-size: 12px;
    }
</style>
