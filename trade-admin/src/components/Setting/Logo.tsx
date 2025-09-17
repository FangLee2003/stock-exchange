import React, {ImgHTMLAttributes} from 'react';

type ILogoProps = ImgHTMLAttributes<HTMLElement>
const Logo = (props: ILogoProps) => {
    return (
        <img
            src={"/logo.png"}
            alt="Logo"
            {...props}
        />
    );
};

export default Logo;