// ESLint flat config for a React+TS frontend
import js from "@eslint/js";
import tseslint from "typescript-eslint";

export default [
  js.configs.recommended,
  ...tseslint.configs.recommended,
  {
    files: ["frontend/src/**/*.{ts,tsx,js,jsx}"],
    ignores: [
      "frontend/build/**",
      "frontend/dist/**",
      "frontend/node_modules/**",
      "frontend/coverage/**",
      "frontend/public/**"
    ],
    languageOptions: {
      ecmaVersion: "latest",
      sourceType: "module"
    },
    rules: {
    }
  }
];
