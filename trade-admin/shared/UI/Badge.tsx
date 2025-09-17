import React, {HTMLAttributes} from 'react';
import {ReactFCWithChildren} from "src/utils/types";

const Badge: ReactFCWithChildren<HTMLAttributes<HTMLSpanElement> & {
    type?: "reject" | 'pending' | 'success'  | any
}> = ({
          children,
          type = "",
          className,
          ...props
      }) => {
    return (
        <span
            {...props}
            className={`w-1/2 h-fit flex justify-center items-center gap-1 p-1 rounded-full mx-auto px-2 py-0.5 text-black text-sm ${className} ${type.toLowerCase() === 'success' ? 'bg-secondary' : type.toLowerCase() === 'reject' ? 'bg-accent' : 'bg-yellow-400'}`}
        >
            {children}
        </span>
    );
};

export default Badge;
