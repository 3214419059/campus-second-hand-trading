<template>
    <div class="main-container">
        <div class="main-content">
            <slot></slot>
        </div>
    </div>
</template>

<script>
    export default {
        name: "PageBody"
    }
</script>

<style scoped>
    .main-container {
        margin-top: 64px;
        display: flex;
        justify-content: center;
        background-color: var(--campus-bg, #f6f7f5);
        min-height: calc(100vh - 64px);
        padding: 20px 0 36px;
    }

    .main-content {
        width: 1200px;
        max-width: calc(100% - 32px);
        min-height: 80vh;
        box-sizing: border-box;
    }

    @media (max-width: 768px) {
        .main-container {
            padding: 12px 0 24px;
        }

        .main-content {
            max-width: calc(100% - 20px);
        }
    }
</style>
