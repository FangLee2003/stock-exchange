import {Head, Html, Main, NextScript} from 'next/document'

export default function Document() {
  return (
    <Html lang="en">
      <Head >
          {/* eslint-disable-next-line @next/next/no-sync-scripts */}
      </Head>
      <body style={{ background: "#EEF7FF" }}>
        <Main />
        <NextScript />
      </body>
    </Html>
  )
}
