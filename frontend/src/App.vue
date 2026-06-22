<template>
  <router-view />
</template>

<script setup lang="ts">
</script>

<style>
body {
  margin: 0;
  padding: 0;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

/* Element Plus 深色主题全局覆盖（仅影响 MainLayout 内的项目页面） */
.app-layout .el-card {
  background: rgba(255, 255, 255, 0.03);
  border-color: rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.8);
}

.app-layout .el-card__header {
  border-bottom-color: rgba(255, 255, 255, 0.06);
  color: rgba(255, 255, 255, 0.9);
}

.app-layout .el-empty__description p {
  color: rgba(255, 255, 255, 0.4);
}

.app-layout .el-loading-mask {
  background-color: rgba(10, 10, 10, 0.8);
}

.app-layout .el-form-item__label {
  color: rgba(255, 255, 255, 0.7) !important;
}

.app-layout .el-input__inner,
.app-layout .el-textarea__inner {
  background-color: rgba(255, 255, 255, 0.04);
  border-color: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.app-layout .el-input__wrapper,
.app-layout .el-select__wrapper,
.app-layout .el-input-number .el-input__wrapper {
  background-color: rgba(255, 255, 255, 0.045);
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.14) inset;
}

.app-layout .el-input__wrapper:hover,
.app-layout .el-select__wrapper:hover,
.app-layout .el-input-number .el-input__wrapper:hover {
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.26) inset;
}

.app-layout .el-input__wrapper.is-focus,
.app-layout .el-select__wrapper.is-focused,
.app-layout .el-input-number .el-input__wrapper.is-focus {
  box-shadow: 0 0 0 1px #409eff inset;
}

.app-layout .el-input-number__decrease,
.app-layout .el-input-number__increase {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 255, 255, 0.14);
  color: rgba(255, 255, 255, 0.78);
}

.app-layout .el-input-number__decrease:hover,
.app-layout .el-input-number__increase:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.14);
}

.app-layout .el-select__placeholder,
.app-layout .el-select__selected-item,
.app-layout .el-select__selected-item span {
  color: rgba(255, 255, 255, 0.86);
}

.app-layout .el-input__inner::placeholder,
.app-layout .el-textarea__inner::placeholder {
  color: rgba(255, 255, 255, 0.25);
}

.app-layout .el-select .el-input .el-select__caret {
  color: rgba(255, 255, 255, 0.4);
}

.app-layout .el-dialog,
.el-overlay .el-dialog {
  background: #1a1a1a;
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.app-layout .el-dialog__title,
.el-overlay .el-dialog__title {
  color: #fff;
}

.app-layout .el-dialog__headerbtn .el-dialog__close,
.el-overlay .el-dialog__headerbtn .el-dialog__close {
  color: rgba(255, 255, 255, 0.5);
}

.el-overlay .el-dialog .el-form-item__label {
  color: rgba(255, 255, 255, 0.7) !important;
}

.el-overlay .el-dialog .el-input__inner,
.el-overlay .el-dialog .el-textarea__inner {
  background-color: rgba(255, 255, 255, 0.04);
  border-color: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.el-overlay .el-dialog .el-input__inner::placeholder,
.el-overlay .el-dialog .el-textarea__inner::placeholder {
  color: rgba(255, 255, 255, 0.25);
}

.el-overlay .el-dialog .el-select .el-input .el-select__caret {
  color: rgba(255, 255, 255, 0.4);
}

.el-overlay .el-dialog .el-input__wrapper {
  background-color: rgba(255, 255, 255, 0.04);
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.1) inset;
}

.el-overlay .el-dialog .el-textarea__inner {
  background-color: rgba(255, 255, 255, 0.04);
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.1) inset;
}

.el-overlay .el-dialog .el-select__wrapper {
  background-color: rgba(255, 255, 255, 0.04);
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.1) inset;
  color: #fff;
}

.el-overlay .el-dialog .el-select__placeholder {
  color: rgba(255, 255, 255, 0.7);
}

.app-layout .el-table {
  background-color: transparent;
  color: rgba(255, 255, 255, 0.8);
}

.app-layout .el-table tr {
  background-color: transparent;
}

.app-layout .el-table th.el-table__cell {
  background-color: rgba(255, 255, 255, 0.04);
  color: rgba(255, 255, 255, 0.6);
}

.app-layout .el-table td.el-table__cell {
  border-bottom-color: rgba(255, 255, 255, 0.06);
}

.app-layout .el-table--enable-row-hover .el-table__body tr:hover > td.el-table__cell {
  background-color: rgba(255, 255, 255, 0.04);
}

.app-layout .el-table__inner-wrapper::before {
  background-color: rgba(255, 255, 255, 0.06);
}

/* Drawer 深色主题 */
.el-overlay .el-drawer {
  background: #1a1a1a;
  border-left: 1px solid rgba(255, 255, 255, 0.08);
}

.el-overlay .el-drawer__header {
  color: #fff;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.el-overlay .el-drawer__title {
  color: #fff;
}

.el-overlay .el-drawer__close-btn {
  color: rgba(255, 255, 255, 0.5);
}

.el-overlay .el-drawer .el-form-item__label {
  color: rgba(255, 255, 255, 0.7) !important;
}

.el-overlay .el-drawer .el-input__wrapper {
  background-color: rgba(255, 255, 255, 0.04);
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.1) inset;
}

.el-overlay .el-drawer .el-input__inner {
  color: #fff;
}

.el-overlay .el-drawer .el-input__inner::placeholder {
  color: rgba(255, 255, 255, 0.25);
}

.el-overlay .el-drawer .el-textarea__inner {
  background-color: rgba(255, 255, 255, 0.04);
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.1) inset;
  color: #fff;
}

.el-overlay .el-drawer .el-textarea__inner::placeholder {
  color: rgba(255, 255, 255, 0.25);
}

.el-overlay .el-drawer .el-select__wrapper {
  background-color: rgba(255, 255, 255, 0.04);
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.1) inset;
  color: #fff;
}

.el-overlay .el-drawer .el-select__placeholder {
  color: rgba(255, 255, 255, 0.7);
}

.el-overlay .el-drawer .el-select .el-select__caret {
  color: rgba(255, 255, 255, 0.4);
}

/* ===== Burgundy Theme – Global Overrides ===== */
.theme-burgundy .el-card {
  background: rgba(109, 31, 58, 0.18) !important;
  border-color: rgba(177, 77, 104, 0.16) !important;
  color: #fff7fa;
}

.theme-burgundy .el-card__header {
  border-bottom-color: rgba(177, 77, 104, 0.14) !important;
  color: #fff7fa;
}

.theme-burgundy .el-empty__description p {
  color: rgba(255, 247, 250, 0.56);
}

.theme-burgundy .el-loading-mask {
  background-color: rgba(21, 6, 14, 0.84);
}

.theme-burgundy .el-form-item__label {
  color: rgba(255, 247, 250, 0.84) !important;
}

.theme-burgundy .el-input__wrapper,
.theme-burgundy .el-select__wrapper,
.theme-burgundy .el-input-number .el-input__wrapper {
  background-color: rgba(177, 77, 104, 0.06) !important;
  box-shadow: 0 0 0 1px rgba(177, 77, 104, 0.15) inset !important;
}

.theme-burgundy .el-input__wrapper:hover,
.theme-burgundy .el-select__wrapper:hover,
.theme-burgundy .el-input-number .el-input__wrapper:hover {
  box-shadow: 0 0 0 1px rgba(220, 109, 134, 0.28) inset !important;
}

.theme-burgundy .el-input__wrapper.is-focus,
.theme-burgundy .el-select__wrapper.is-focused,
.theme-burgundy .el-input-number .el-input__wrapper.is-focus {
  box-shadow: 0 0 0 1px #dc6d86 inset !important;
}

.theme-burgundy .el-input__inner,
.theme-burgundy .el-textarea__inner {
  background-color: rgba(177, 77, 104, 0.06);
  border-color: rgba(177, 77, 104, 0.15);
  color: #fff7fa;
}

.theme-burgundy .el-select__placeholder,
.theme-burgundy .el-select__selected-item,
.theme-burgundy .el-select__selected-item span {
  color: rgba(255, 247, 250, 0.92);
}

.theme-burgundy .el-input__inner::placeholder,
.theme-burgundy .el-textarea__inner::placeholder {
  color: rgba(255, 247, 250, 0.42);
}

.theme-burgundy .el-select .el-input .el-select__caret,
.theme-burgundy .el-select .el-select__caret {
  color: rgba(255, 247, 250, 0.62);
}

.theme-burgundy .el-button--primary {
  background: linear-gradient(135deg, #8d2948, #b14d68) !important;
  border: none !important;
  color: #fff !important;
}

.theme-burgundy .el-button--primary:hover {
  box-shadow: 0 0 20px rgba(177, 77, 104, 0.32) !important;
  opacity: 0.94;
}

.theme-burgundy .el-tag {
  border-color: rgba(177, 77, 104, 0.22);
}

.theme-burgundy .el-table {
  background-color: transparent !important;
  color: #fff7fa;
}

.theme-burgundy .el-table tr {
  background-color: transparent !important;
}

.theme-burgundy .el-table th.el-table__cell {
  background-color: rgba(177, 77, 104, 0.07) !important;
  color: rgba(255, 247, 250, 0.78);
}

.theme-burgundy .el-table td.el-table__cell {
  border-bottom-color: rgba(177, 77, 104, 0.09);
}

.theme-burgundy .el-table--enable-row-hover .el-table__body tr:hover > td.el-table__cell {
  background-color: rgba(177, 77, 104, 0.07) !important;
}

.theme-burgundy .el-table__inner-wrapper::before {
  background-color: rgba(177, 77, 104, 0.1);
}

.theme-burgundy ~ .el-overlay .el-dialog,
.theme-burgundy .el-dialog {
  background: rgba(27, 8, 19, 0.94) !important;
  border: 1px solid rgba(177, 77, 104, 0.17) !important;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.52), 0 0 60px rgba(177, 77, 104, 0.06);
}

.theme-burgundy ~ .el-overlay .el-dialog__title,
.theme-burgundy .el-dialog__title {
  color: #fff7fa !important;
}

.theme-burgundy ~ .el-overlay .el-drawer {
  background: rgba(27, 8, 19, 0.95) !important;
  border-left: 1px solid rgba(177, 77, 104, 0.16) !important;
}

.theme-burgundy ~ .el-overlay .el-drawer__header {
  border-bottom: 1px solid rgba(177, 77, 104, 0.14);
}

.theme-burgundy ~ .el-overlay .el-drawer__title {
  color: #fff7fa !important;
}

.theme-burgundy ~ .el-overlay .el-drawer .el-input__wrapper,
.theme-burgundy ~ .el-overlay .el-drawer .el-select__wrapper {
  background-color: rgba(177, 77, 104, 0.06) !important;
  box-shadow: 0 0 0 1px rgba(177, 77, 104, 0.15) inset !important;
}

.theme-burgundy ~ .el-overlay .el-drawer .el-input__inner,
.theme-burgundy ~ .el-overlay .el-drawer .el-textarea__inner {
  color: #fff7fa;
}

.theme-burgundy ~ .el-overlay .el-drawer .el-textarea__inner {
  background-color: rgba(177, 77, 104, 0.06);
  box-shadow: 0 0 0 1px rgba(177, 77, 104, 0.15) inset;
}

.theme-burgundy .el-segmented {
  background: rgba(177, 77, 104, 0.08) !important;
}

.theme-burgundy .el-tabs__item {
  color: rgba(255, 247, 250, 0.7) !important;
}

.theme-burgundy .el-tabs__item.is-active {
  color: #dc6d86 !important;
}

.theme-burgundy .el-tabs__active-bar {
  background: linear-gradient(90deg, #8d2948, #dc6d86) !important;
}

/* ===== Sakura (简约白) Theme – Global Overrides ===== */
.theme-sakura .el-card {
  background: #ffffff !important;
  border-color: rgba(244, 143, 177, 0.18) !important;
  color: #4a3b41;
  box-shadow: 0 8px 26px rgba(244, 143, 177, 0.1) !important;
}

.theme-sakura .el-card__header {
  border-bottom-color: rgba(244, 143, 177, 0.16) !important;
  color: #3a2e33;
}

.theme-sakura .el-empty__description p {
  color: rgba(74, 59, 65, 0.5);
}

.theme-sakura .el-loading-mask {
  background-color: rgba(253, 247, 249, 0.82);
}

.theme-sakura .el-form-item__label {
  color: rgba(74, 59, 65, 0.82) !important;
}

.theme-sakura .el-input__wrapper,
.theme-sakura .el-select__wrapper,
.theme-sakura .el-input-number .el-input__wrapper {
  background-color: #fff !important;
  box-shadow: 0 0 0 1px rgba(244, 143, 177, 0.28) inset !important;
}

.theme-sakura .el-input__wrapper:hover,
.theme-sakura .el-select__wrapper:hover,
.theme-sakura .el-input-number .el-input__wrapper:hover {
  box-shadow: 0 0 0 1px rgba(236, 64, 122, 0.4) inset !important;
}

.theme-sakura .el-input__wrapper.is-focus,
.theme-sakura .el-select__wrapper.is-focused,
.theme-sakura .el-input-number .el-input__wrapper.is-focus {
  box-shadow: 0 0 0 1px #ec407a inset !important;
}

.theme-sakura .el-input__inner,
.theme-sakura .el-textarea__inner {
  background-color: #fff;
  border-color: rgba(244, 143, 177, 0.28);
  color: #4a3b41;
}

.theme-sakura .el-select__placeholder,
.theme-sakura .el-select__selected-item,
.theme-sakura .el-select__selected-item span {
  color: #4a3b41;
}

.theme-sakura .el-input__inner::placeholder,
.theme-sakura .el-textarea__inner::placeholder {
  color: rgba(74, 59, 65, 0.38);
}

.theme-sakura .el-select .el-input .el-select__caret,
.theme-sakura .el-select .el-select__caret {
  color: rgba(74, 59, 65, 0.5);
}

.theme-sakura .el-input-number__decrease,
.theme-sakura .el-input-number__increase {
  background: rgba(244, 143, 177, 0.1);
  border-color: rgba(244, 143, 177, 0.24);
  color: #8a6470;
}

.theme-sakura .el-input-number__decrease:hover,
.theme-sakura .el-input-number__increase:hover {
  color: #d81b60;
  background: rgba(244, 143, 177, 0.18);
}

.theme-sakura .el-button--primary {
  background: linear-gradient(135deg, #f48fb1, #ec6f9e) !important;
  border: none !important;
  color: #fff !important;
}

.theme-sakura .el-button--primary:hover {
  box-shadow: 0 0 20px rgba(244, 143, 177, 0.4) !important;
  opacity: 0.94;
}

.theme-sakura .el-tag {
  border-color: rgba(244, 143, 177, 0.26);
}

.theme-sakura .el-table {
  background-color: transparent !important;
  color: #4a3b41;
}

.theme-sakura .el-table tr {
  background-color: transparent !important;
}

.theme-sakura .el-table th.el-table__cell {
  background-color: rgba(244, 143, 177, 0.08) !important;
  color: rgba(74, 59, 65, 0.72);
}

.theme-sakura .el-table td.el-table__cell {
  border-bottom-color: rgba(244, 143, 177, 0.14);
}

.theme-sakura .el-table--enable-row-hover .el-table__body tr:hover > td.el-table__cell {
  background-color: rgba(244, 143, 177, 0.08) !important;
}

.theme-sakura .el-table__inner-wrapper::before {
  background-color: rgba(244, 143, 177, 0.16);
}

.theme-sakura ~ .el-overlay .el-dialog,
.theme-sakura .el-dialog {
  background: #ffffff !important;
  border: 1px solid rgba(244, 143, 177, 0.2) !important;
  box-shadow: 0 20px 60px rgba(244, 143, 177, 0.18) !important;
}

.theme-sakura ~ .el-overlay .el-dialog__title,
.theme-sakura .el-dialog__title {
  color: #3a2e33 !important;
}

.theme-sakura ~ .el-overlay .el-dialog .el-form-item__label {
  color: rgba(74, 59, 65, 0.82) !important;
}

.theme-sakura ~ .el-overlay .el-dialog .el-input__wrapper,
.theme-sakura ~ .el-overlay .el-dialog .el-select__wrapper,
.theme-sakura ~ .el-overlay .el-dialog .el-textarea__inner {
  background-color: #fff !important;
  box-shadow: 0 0 0 1px rgba(244, 143, 177, 0.28) inset !important;
}

.theme-sakura ~ .el-overlay .el-dialog .el-input__inner,
.theme-sakura ~ .el-overlay .el-dialog .el-textarea__inner {
  color: #4a3b41;
}

.theme-sakura ~ .el-overlay .el-dialog .el-input__inner::placeholder,
.theme-sakura ~ .el-overlay .el-dialog .el-textarea__inner::placeholder {
  color: rgba(74, 59, 65, 0.38);
}

.theme-sakura ~ .el-overlay .el-dialog .el-select__placeholder {
  color: rgba(74, 59, 65, 0.6);
}

.theme-sakura ~ .el-overlay .el-drawer {
  background: #ffffff !important;
  border-left: 1px solid rgba(244, 143, 177, 0.18) !important;
}

.theme-sakura ~ .el-overlay .el-drawer__header,
.theme-sakura ~ .el-overlay .el-drawer__title {
  color: #3a2e33 !important;
  border-bottom-color: rgba(244, 143, 177, 0.14);
}

.theme-sakura ~ .el-overlay .el-drawer .el-input__wrapper,
.theme-sakura ~ .el-overlay .el-drawer .el-select__wrapper,
.theme-sakura ~ .el-overlay .el-drawer .el-textarea__inner {
  background-color: #fff !important;
  box-shadow: 0 0 0 1px rgba(244, 143, 177, 0.28) inset !important;
}

.theme-sakura ~ .el-overlay .el-drawer .el-input__inner,
.theme-sakura ~ .el-overlay .el-drawer .el-textarea__inner {
  color: #4a3b41;
}

.theme-sakura .el-segmented {
  background: rgba(244, 143, 177, 0.1) !important;
}

.theme-sakura .el-tabs__item {
  color: rgba(74, 59, 65, 0.66) !important;
}

.theme-sakura .el-tabs__item.is-active {
  color: #ec407a !important;
}

.theme-sakura .el-tabs__active-bar {
  background: linear-gradient(90deg, #f48fb1, #ec407a) !important;
}

</style>
