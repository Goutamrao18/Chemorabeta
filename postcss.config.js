import tailwindcss from 'tailwindcss';
import autoprefixer from 'autoprefixer';
import selectorParser from 'postcss-selector-parser';

/**
 * Workaround for postcss-selector-parser v7 override with tailwindcss v3:
 * When Tailwind assigns an already-escaped class selector to `node.value`,
 * postcss-selector-parser v7 re-escapes backslashes into `\\\:` / `\\\[`.
 * Copying `node.value` to `node.raws.value` restores the intended single escape.
 */
const fixDoubleEscapedSelectors = () => ({
  postcssPlugin: 'fix-double-escaped-tailwind-selectors',
  Rule(rule) {
    if (!rule.selector || !rule.selector.includes('\\\\')) return;
    rule.selector = selectorParser((selectors) => {
      selectors.walkClasses((node) => {
        if (node.value && node.value.includes('\\') && node.raws && typeof node.raws.value === 'string') {
          node.raws.value = node.value;
        }
      });
    }).processSync(rule.selector);
  },
});
fixDoubleEscapedSelectors.postcss = true;

export default {
  plugins: [
    tailwindcss(),
    fixDoubleEscapedSelectors(),
    autoprefixer(),
  ],
};
