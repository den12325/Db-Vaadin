import '@vaadin/polymer-legacy-adapter/style-modules.js';
import '@vaadin/vertical-layout/theme/lumo/vaadin-vertical-layout.js';
import '@vaadin/app-layout/theme/lumo/vaadin-app-layout.js';
import '@vaadin/tabs/theme/lumo/vaadin-tabs.js';
import '@vaadin/tabs/theme/lumo/vaadin-tab.js';
import '@vaadin/tooltip/theme/lumo/vaadin-tooltip.js';
import '@vaadin/horizontal-layout/theme/lumo/vaadin-horizontal-layout.js';
import '@vaadin/grid/theme/lumo/vaadin-grid.js';
import '@vaadin/grid/theme/lumo/vaadin-grid-column.js';
import '@vaadin/grid/theme/lumo/vaadin-grid-sorter.js';
import '@vaadin/checkbox/theme/lumo/vaadin-checkbox.js';
import 'Frontend/generated/jar-resources/flow-component-renderer.js';
import 'Frontend/generated/jar-resources/gridConnector.ts';
import 'Frontend/generated/jar-resources/vaadin-grid-flow-selection-column.js';
import '@vaadin/grid/theme/lumo/vaadin-grid-column-group.js';
import 'Frontend/generated/jar-resources/lit-renderer.ts';
import '@vaadin/context-menu/theme/lumo/vaadin-context-menu.js';
import 'Frontend/generated/jar-resources/contextMenuConnector.js';
import 'Frontend/generated/jar-resources/contextMenuTargetConnector.js';
import 'Frontend/generated/jar-resources/disableOnClickFunctions.js';
import '@vaadin/text-field/theme/lumo/vaadin-text-field.js';
import '@vaadin/combo-box/theme/lumo/vaadin-combo-box.js';
import 'Frontend/generated/jar-resources/comboBoxConnector.js';
import '@vaadin/multi-select-combo-box/theme/lumo/vaadin-multi-select-combo-box.js';
import '@vaadin/button/theme/lumo/vaadin-button.js';
import '@vaadin/icons/vaadin-iconset.js';
import '@vaadin/icon/theme/lumo/vaadin-icon.js';
import '@vaadin/dialog/theme/lumo/vaadin-dialog.js';
import '@vaadin/confirm-dialog/theme/lumo/vaadin-confirm-dialog.js';
import '@vaadin/board/theme/lumo/vaadin-board.js';
import '@vaadin/board/theme/lumo/vaadin-board-row.js';
import '@vaadin/charts/theme/lumo/vaadin-chart.js';
import '@vaadin/common-frontend/ConnectionIndicator.js';
import '@vaadin/vaadin-lumo-styles/color-global.js';
import '@vaadin/vaadin-lumo-styles/typography-global.js';
import '@vaadin/vaadin-lumo-styles/sizing.js';
import '@vaadin/vaadin-lumo-styles/spacing.js';
import '@vaadin/vaadin-lumo-styles/style.js';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset.js';
import 'Frontend/generated/jar-resources/ReactRouterOutletElement.tsx';

const loadOnDemand = (key) => {
  const pending = [];
  if (key === 'f663b5b71b1605a59133db670377c8b33f1dcc1c54cc9980bcdd49bc981dee2f') {
    pending.push(import('./chunks/chunk-2e7af016a201fd0d03e9a09a22cbc3ef90197eb0167f06d421e873aa722f6f9c.js'));
  }
  if (key === 'e05c50c7098cbc33d173227c341d158df41ed1c835b1ba38a573c21d8d88ad33') {
    pending.push(import('./chunks/chunk-13cbc54a4cf5b77205a62da133627acea5577252b2d004cca97241209b4fd3ae.js'));
  }
  if (key === 'c3909aba94e17536092e5bd5eeb6b440ff2dfa05e74fa41e1dff249de83364d4') {
    pending.push(import('./chunks/chunk-2e7af016a201fd0d03e9a09a22cbc3ef90197eb0167f06d421e873aa722f6f9c.js'));
  }
  if (key === 'f4ad2c38b1701139a8ecd39f68b2155473c05f2fd4f9afb0dc9dd4a68b4e4d46') {
    pending.push(import('./chunks/chunk-e47312fba42d8dc3a3ffcba2d727e99d0e1584a9dfa145041f89f1600d75535b.js'));
  }
  if (key === '0808ef0ef072a321065008a3e89f91d9904b695b479d29704791d2778f44f5a0') {
    pending.push(import('./chunks/chunk-e47312fba42d8dc3a3ffcba2d727e99d0e1584a9dfa145041f89f1600d75535b.js'));
  }
  return Promise.all(pending);
}

window.Vaadin = window.Vaadin || {};
window.Vaadin.Flow = window.Vaadin.Flow || {};
window.Vaadin.Flow.loadOnDemand = loadOnDemand;
window.Vaadin.Flow.resetFocus = () => {
 let ae=document.activeElement;
 while(ae&&ae.shadowRoot) ae = ae.shadowRoot.activeElement;
 return !ae || ae.blur() || ae.focus() || true;
}