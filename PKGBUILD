pkgname=kaishiro-auctor
pkgver=1.1.0
pkgrel=2
pkgdesc="Dynamic authentication wrapper for Linux."
arch=('x86_64')
url="https://github.com/kaishirojuancarlos/auctor"
license=('MPL-2.0')

depends=('bash' 'coreutils' 'fontconfig' 'freetype2' 'java-runtime>=25' 'libxi' 'libx11' 'libxext' 'libxrender' 'libxt' 'libxtst' 'pam' 'sudo')
optdepends=('zsh: Zsh command-line completion support')
makedepends=('gradle')

_commit=3d3c585117cb310d9ca8e4cc9b18f80778bb11e0
source=(
  "$pkgname-$pkgver.tar.gz::https://github.com/kaishirojuancarlos/auctor/archive/$_commit.tar.gz"
  "auctor-executor::file://$startdir/scripts/executor"
  "auctor-zsh-completion::file://$startdir/completions/_auctor"
)
sha256sums=('68230d4b5a3d9541a79139441031e844600deb4a048a9e3ff89cbbee77c2a6c2' 'SKIP' 'SKIP')

build() {
  cd "$srcdir/Auctor-$_commit"
  gradle --no-daemon :application:clean :application:shadowJar
}

package() {
  cd "$srcdir/Auctor-$_commit"
  install -Dm644 application/build/libs/auctor.jar "$pkgdir/usr/share/auctor/auctor.jar"
  install -Dm755 "$srcdir/auctor-executor" "$pkgdir/usr/bin/auctor"
  install -Dm644 "$srcdir/auctor-zsh-completion" "$pkgdir/usr/share/zsh/site-functions/_auctor"
  install -Dm644 README.md "$pkgdir/usr/share/doc/$pkgname/README.md"
  install -Dm644 LICENSE "$pkgdir/usr/share/licenses/$pkgname/LICENSE"
}
