import Image from "next/image";
import Link from "next/link";

export const Logo = () => {
  return (
    <Link href="/" className="flex items-center space-x-2 px-4 py-3">
      <Image src="/icons/logo.svg" alt="Logo" width={48} height={48} />
    </Link>
  );
};
