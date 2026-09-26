export default {
  extends: ['stylelint-config-standard', 'stylelint-config-standard-vue'],
  rules: {
    'selector-class-pattern': null,
    'custom-property-pattern': null,
    'declaration-empty-line-before': null,
    'color-function-notation': 'legacy',
    'alpha-value-notation': 'number'
  }
}
