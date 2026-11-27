/** Tailwind CSS: varre as JSPs e gera só as classes usadas em src/main/webapp/css/app.css */
module.exports = {
  content: ["./src/main/webapp/**/*.jsp"],
  theme: { extend: {} },
  plugins: [],
};
